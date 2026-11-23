package words.com.fileservicev2.features.files.main.services;

import org.springframework.web.multipart.MultipartFile;
import words.backend.authmodule.net.models.User;
import words.com.fileservicev2.features.files.main.models.UploadResult;

import java.io.IOException;
import java.util.List;

public interface UploadService {

    UploadResult upload(MultipartFile file, User user) throws IOException;

    List<String> getSupportedExtensions();
}
