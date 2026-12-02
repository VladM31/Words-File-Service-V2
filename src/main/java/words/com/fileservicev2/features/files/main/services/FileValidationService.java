package words.com.fileservicev2.features.files.main.services;

public interface FileValidationService {

    /**
     * Validates a batch of PENDING files one by one and releases files stuck in VALIDATING.
     */
    void process();
}
