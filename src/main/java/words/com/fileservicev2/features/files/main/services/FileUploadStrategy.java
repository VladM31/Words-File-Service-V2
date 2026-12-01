package words.com.fileservicev2.features.files.main.services;

import org.springframework.web.multipart.MultipartFile;
import ua.nure.words.gateway.userctx.User;
import words.com.fileservicev2.features.files.main.enums.FileDirectory;
import words.com.fileservicev2.features.files.main.models.UploadResult;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Set;

public interface FileUploadStrategy {

    boolean canUpload(String fileName);

    /**
     * Stores the file. A strategy that validates asynchronously puts it into the temp directory and returns
     * the PENDING status; the others store it in its final place and return DONE.
     */
    UploadResult upload(MultipartFile file, User user) throws IOException;

    /**
     * Slow validation of a file stored as PENDING; only strategies returning PENDING from {@link #upload} need it.
     *
     * @throws words.com.fileservicev2.features.files.main.exceptions.UploadFileException if the content is not allowed
     */
    default void validate(Path file) throws IOException {
    }

    Set<String> getSupportedExtensions();

    FileDirectory getFileDirectory();
}
