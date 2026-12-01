package words.com.fileservicev2.features.files.main.models;

import org.springframework.lang.Nullable;
import words.com.fileservicev2.features.files.main.enums.FileStatus;

public record DownloadResult(
        @Nullable byte[] content,
        String extension,
        FileStatus status
) {
}
