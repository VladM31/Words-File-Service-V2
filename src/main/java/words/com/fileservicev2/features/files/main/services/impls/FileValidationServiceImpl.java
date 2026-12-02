package words.com.fileservicev2.features.files.main.services.impls;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import words.com.fileservicev2.configs.props.FileValidationProps;
import words.com.fileservicev2.features.files.db.daos.FileMetadataDao;
import words.com.fileservicev2.features.files.db.entities.FileMetadataEntity;
import words.com.fileservicev2.features.files.db.searches.FileMetadataSearch;
import words.com.fileservicev2.features.files.main.enums.FileStatus;
import words.com.fileservicev2.features.files.main.exceptions.UploadFileException;
import words.com.fileservicev2.features.files.main.mappers.FileDirectionMapper;
import words.com.fileservicev2.features.files.main.services.FileUploadStrategy;
import words.com.fileservicev2.features.files.main.services.FileValidationService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@Service
@RequiredArgsConstructor
class FileValidationServiceImpl implements FileValidationService {
    private static final String CREATED_AT_FIELD = "createdAt";

    private final AtomicBoolean processing = new AtomicBoolean();
    private final FileMetadataDao fileMetadataDao;
    private final FileDirectionMapper fileDirectionMapper;
    private final FileValidationProps fileValidationProps;
    private final List<FileUploadStrategy> uploadStrategies;

    @Override
    public void process() {
        // a run longer than the scheduler period must not pile up; claiming keeps several instances safe
        if (!processing.compareAndSet(false, true)) {
            return;
        }

        try {
            fileMetadataDao.releaseStale(
                    OffsetDateTime.now().minus(fileValidationProps.staleTimeout()),
                    fileValidationProps.maxAttempts()
            );

            var search = FileMetadataSearch.builder().status(FileStatus.PENDING).build();
            var pageable = PageRequest.of(0, fileValidationProps.batchSize(), Sort.by(CREATED_AT_FIELD));
            fileMetadataDao.findBy(search, pageable).forEach(entity -> validate(entity.getId()));
        } finally {
            processing.set(false);
        }
    }

    private void validate(String id) {
        if (!fileMetadataDao.claim(id)) {
            return;
        }

        var entity = fileMetadataDao.findBy(FileMetadataSearch.builder().fileMetadataId(id).build()).get(0);
        try {
            var tempFile = resolveTempFile(entity);
            findStrategy(entity.getFilename()).validate(tempFile);
            moveToFinalDirectory(entity, tempFile);
            finish(entity, FileStatus.DONE, null);
            log.info("File validated: {}", entity.getFilename());
        } catch (UploadFileException e) {
            log.warn("File rejected: {}, reason: {}", entity.getFilename(), e.getMessage());
            deleteTempFile(entity);
            finish(entity, FileStatus.REJECTED, e.getMessage());
        } catch (Exception e) {
            handleTechnicalError(entity, e);
        }
    }

    private void handleTechnicalError(FileMetadataEntity entity, Exception e) {
        var hasAttempts = entity.getValidationAttempts() < fileValidationProps.maxAttempts();
        log.error("File validation failed: {}, attempt {}", entity.getFilename(), entity.getValidationAttempts(), e);

        if (hasAttempts) {
            finish(entity, FileStatus.PENDING, null);
            return;
        }

        deleteTempFile(entity);
        finish(entity, FileStatus.FAILED, null);
    }

    private void finish(FileMetadataEntity entity, FileStatus status, String rejectReason) {
        entity.setStatus(status);
        entity.setRejectReason(rejectReason);
        entity.setUpdatedAt(OffsetDateTime.now());
        fileMetadataDao.update(List.of(entity));
    }

    private FileUploadStrategy findStrategy(String fileName) {
        return uploadStrategies.stream()
                .filter(strategy -> strategy.canUpload(fileName))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No strategy for file: " + fileName));
    }

    private Path resolveTempFile(FileMetadataEntity entity) {
        return fileDirectionMapper.getTempDirectoryPath(entity.getDirectory())
                .orElseThrow(() -> new IllegalStateException("No temp directory for: " + entity.getDirectory()))
                .resolve(entity.getFilename());
    }

    private void moveToFinalDirectory(FileMetadataEntity entity, Path tempFile) throws IOException {
        var directory = fileDirectionMapper.getDirectoryPath(entity.getDirectory())
                .orElseThrow(() -> new IllegalStateException("Invalid directory for file: " + entity.getDirectory()));

        Files.createDirectories(directory);
        Files.move(tempFile, directory.resolve(entity.getFilename()));
    }

    private void deleteTempFile(FileMetadataEntity entity) {
        try {
            Files.deleteIfExists(resolveTempFile(entity));
        } catch (Exception e) {
            log.warn("Failed to delete temp file: {}", entity.getFilename(), e);
        }
    }
}
