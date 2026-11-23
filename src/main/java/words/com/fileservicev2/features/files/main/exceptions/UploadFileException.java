package words.com.fileservicev2.features.files.main.exceptions;

public class UploadFileException extends RuntimeException {

    public UploadFileException(String message) {
        super(message);
    }

    public UploadFileException(String message, Throwable cause) {
        super(message, cause);
    }
}
