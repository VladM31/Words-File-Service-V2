package words.com.fileservicev2.features.files.main.services.impls;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import ua.nure.words.gateway.userctx.User;
import words.com.fileservicev2.features.files.db.daos.FileMetadataDao;
import words.com.fileservicev2.features.files.main.exceptions.UploadFileException;
import words.com.fileservicev2.features.files.main.mappers.FileMetadataMapper;
import words.com.fileservicev2.features.files.main.models.UploadResult;
import words.com.fileservicev2.features.files.main.services.FileUploadStrategy;
import words.com.fileservicev2.features.files.main.services.UploadService;

import java.io.IOException;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
class UploadServiceImpl implements UploadService {
    private final List<FileUploadStrategy> uploadStrategies;
    private final FileMetadataDao fileMetadataDao;
    private final FileMetadataMapper fileMetadataMapper;

    @Override
    public UploadResult upload(MultipartFile file, User user) throws IOException {
        var fileName = file.getOriginalFilename();
        log.info("User {} is uploading file: {}", user.phoneNumber(), fileName);
        if (!StringUtils.hasText(fileName)) {
            throw new UploadFileException("File name is empty.");
        }

        var result = findStrategy(fileName).upload(file, user);
        fileMetadataDao.save(fileMetadataMapper.toEntity(result, user));
        log.info("File uploaded: {}, status: {}", result.fileName(), result.status());

        return result;
    }

    @Override
    public List<String> getSupportedExtensions() {
        return uploadStrategies.stream()
                .map(FileUploadStrategy::getSupportedExtensions)
                .flatMap(Set::stream)
                .toList();
    }

    private FileUploadStrategy findStrategy(String fileName) {
        return uploadStrategies.stream()
                .filter(strategy -> strategy.canUpload(fileName))
                .findFirst()
                .orElseThrow(() -> new UploadFileException("Unsupported file type."));
    }
}
