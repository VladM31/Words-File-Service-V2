package words.com.fileservicev2.features.files.main.services.impls;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import words.com.fileservicev2.features.files.db.daos.FileMetadataDao;
import words.com.fileservicev2.features.files.db.entities.FileMetadataEntity;
import words.com.fileservicev2.features.files.main.enums.FileStatus;
import words.com.fileservicev2.features.files.main.exceptions.StoredFileNotFoundException;
import words.com.fileservicev2.features.files.main.mappers.FileDirectionMapper;
import words.com.fileservicev2.features.files.main.mappers.FileMetadataSearchMapper;
import words.com.fileservicev2.features.files.main.models.DownloadFilter;
import words.com.fileservicev2.features.files.main.models.DownloadResult;
import words.com.fileservicev2.features.files.main.services.DownloadService;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Service
@RequiredArgsConstructor
class DownloadServiceImpl implements DownloadService {
    private final FileMetadataDao fileMetadataDao;
    private final FileDirectionMapper fileDirectionMapper;
    private final FileMetadataSearchMapper fileMetadataSearchMapper;

    @Override
    public DownloadResult download(DownloadFilter filter) {
        var metadata = findMetadata(filter);

        return switch (metadata.getStatus()) {
            case DONE ->
                    new DownloadResult(readContent(resolvePath(metadata)), metadata.getExtension(), FileStatus.DONE);
            case PENDING, VALIDATING -> new DownloadResult(null, metadata.getExtension(), metadata.getStatus());
            case REJECTED, FAILED ->
                    throw new StoredFileNotFoundException("File is not available: " + filter.fileName());
        };
    }

    private FileMetadataEntity findMetadata(DownloadFilter filter) {
        var search = fileMetadataSearchMapper.toAccessibleSearch(filter.user(), List.of(filter.fileName()));

        return fileMetadataDao.findBy(search, Pageable.ofSize(1))
                .stream()
                .findFirst()
                .orElseThrow(() -> new StoredFileNotFoundException("File not found: " + filter.fileName()));
    }

    private Path resolvePath(FileMetadataEntity metadata) {
        var directory = fileDirectionMapper.getDirectoryPath(metadata.getDirectory())
                .orElseThrow(() -> new IllegalStateException("Invalid directory for file: " + metadata.getDirectory()));

        var filePath = directory.resolve(metadata.getFilename());
        if (Files.notExists(filePath)) {
            throw new StoredFileNotFoundException("File does not exist: " + metadata.getFilename());
        }

        return filePath;
    }

    private byte[] readContent(Path filePath) {
        try {
            return Files.readAllBytes(filePath);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read file: " + filePath.getFileName(), e);
        }
    }
}
