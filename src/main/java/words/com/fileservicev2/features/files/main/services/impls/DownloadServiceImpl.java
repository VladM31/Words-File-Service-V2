package words.com.fileservicev2.features.files.main.services.impls;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import words.backend.authmodule.net.models.Role;
import words.com.fileservicev2.features.files.db.daos.FileMetadataDao;
import words.com.fileservicev2.features.files.db.entities.FileMetadataEntity;
import words.com.fileservicev2.features.files.db.searches.FileMetadataSearch;
import words.com.fileservicev2.features.files.main.enums.LogicalOperator;
import words.com.fileservicev2.features.files.main.exceptions.StoredFileNotFoundException;
import words.com.fileservicev2.features.files.main.mappers.FileDirectionMapper;
import words.com.fileservicev2.features.files.main.models.DownloadFilter;
import words.com.fileservicev2.features.files.main.models.DownloadResult;
import words.com.fileservicev2.features.files.main.services.DownloadService;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
@RequiredArgsConstructor
class DownloadServiceImpl implements DownloadService {
    private final FileMetadataDao fileMetadataDao;
    private final FileDirectionMapper fileDirectionMapper;

    @Override
    public DownloadResult download(DownloadFilter filter) {
        var metadata = findMetadata(filter);
        var content = readContent(resolvePath(metadata));

        return new DownloadResult(content, metadata.getExtension());
    }

    private FileMetadataEntity findMetadata(DownloadFilter filter) {
        var search = FileMetadataSearch.builder().fileName(filter.fileName());

        if (filter.user().role() != Role.ADMINISTRATION) {
            search.subSearch(FileMetadataSearch.builder()
                    .ownerId(filter.user().id())
                    .hasOwnerId(false)
                    .logicalOperator(LogicalOperator.OR)
                    .build());
        }

        return fileMetadataDao.findBy(search.build(), Pageable.ofSize(1))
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
