package words.com.fileservicev2.features.files.main.exceptions;

public class StoredFileNotFoundException extends RuntimeException {
    public StoredFileNotFoundException(String message) {
        super(message);
    }
}
