package words.com.fileservicev2.features.files.main.services;

import org.springframework.web.multipart.MultipartFile;
import words.backend.authmodule.net.models.User;
import words.com.fileservicev2.features.files.main.enums.FileDirectory;
import words.com.fileservicev2.features.files.main.models.UploadResult;

import java.io.IOException;
import java.util.Set;

public interface FileUploadStrategy {

    boolean canUpload(String fileName);

    UploadResult upload(MultipartFile file, User user) throws IOException;

    Set<String> getSupportedExtensions();

    FileDirectory getFileDirectory();
}
