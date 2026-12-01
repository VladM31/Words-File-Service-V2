package words.com.fileservicev2.features.files.main.mappers;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ua.nure.words.gateway.userctx.Role;
import ua.nure.words.gateway.userctx.User;
import words.com.fileservicev2.features.files.db.entities.FileMetadataEntity;
import words.com.fileservicev2.features.files.main.enums.CreationType;
import words.com.fileservicev2.features.files.main.enums.FileDirectory;
import words.com.fileservicev2.features.files.main.enums.FileStatus;
import words.com.fileservicev2.features.files.main.models.UploadResult;
import words.com.fileservicev2.features.files.main.services.FileUploadStrategy;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class FileMetadataMapper {
    private final Map<String, FileDirectory> fileDirectoryMap = new HashMap<>();
    private final List<FileUploadStrategy> uploadServices;

    @PostConstruct
    private void init() {
        for (FileUploadStrategy uploadService : uploadServices) {
            for (String supportedExtension : uploadService.getSupportedExtensions()) {
                fileDirectoryMap.put(supportedExtension, uploadService.getFileDirectory());
            }
        }
    }

    public FileMetadataEntity toEntity(UploadResult uploadResult, User user) {
        var now = OffsetDateTime.now();
        var extension = getExtension(uploadResult.fileName());

        return FileMetadataEntity.builder()
                .id(UUID.randomUUID().toString())
                .ownerId(user.role() == Role.ADMINISTRATION ? null : user.id())
                .filename(uploadResult.fileName())
                .extension(extension)
                .directory(fileDirectoryMap.get(extension))
                .status(uploadResult.status())
                .creationType(CreationType.UPLOADED)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public FileMetadataEntity toImportedEntity(FileMetadataEntity entity, User user) {
        var now = OffsetDateTime.now();

        return FileMetadataEntity.builder()
                .id(UUID.randomUUID().toString())
                .ownerId(user.id())
                .filename(entity.getFilename())
                .extension(entity.getExtension())
                .directory(entity.getDirectory())
                .status(FileStatus.DONE)
                .creationType(CreationType.IMPORTED)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    private String getExtension(String fileName) {
        int lastIndexOfDot = fileName.lastIndexOf('.');
        if (lastIndexOfDot == -1 || lastIndexOfDot == fileName.length() - 1) {
            return null; // No extension found
        }
        return fileName.substring(lastIndexOfDot + 1).toLowerCase();
    }
}
