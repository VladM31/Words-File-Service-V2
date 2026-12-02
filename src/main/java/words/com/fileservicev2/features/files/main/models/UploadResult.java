package words.com.fileservicev2.features.files.main.models;

import words.com.fileservicev2.features.files.main.enums.FileStatus;

public record UploadResult(
        String fileName,
        FileStatus status
) {

    public UploadResult(String fileName) {
        this(fileName, FileStatus.DONE);
    }
}
