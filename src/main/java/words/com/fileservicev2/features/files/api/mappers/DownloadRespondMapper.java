package words.com.fileservicev2.features.files.api.mappers;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import words.com.fileservicev2.features.files.main.enums.FileStatus;
import words.com.fileservicev2.features.files.main.models.DownloadResult;

import java.util.Base64;

@Component
public class DownloadRespondMapper {
    private static final String FILE_STATUS_HEADER = "X-File-Status";
    private static final String MEDIA_TYPE_WEBP = "image/webp";
    private static final int RETRY_AFTER_SECONDS = 10;
    // 1x1 transparent WebP shown by clients while the real image is still being validated
    private static final byte[] PLACEHOLDER = Base64.getDecoder()
            .decode("UklGRhoAAABXRUJQVlA4TA0AAAAvAAAAEAcQERGIiP4HAA==");

    public ResponseEntity<Resource> toResponseEntity(DownloadResult result) {
        if (result.status() != FileStatus.DONE) {
            return toPlaceholder(result.status());
        }

        ByteArrayResource resource = new ByteArrayResource(result.content());
        return ResponseEntity.ok()
                .header(FILE_STATUS_HEADER, FileStatus.DONE.name())
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"file." + result.extension() + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    private ResponseEntity<Resource> toPlaceholder(FileStatus status) {
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .header(FILE_STATUS_HEADER, status.name())
                .header(HttpHeaders.RETRY_AFTER, String.valueOf(RETRY_AFTER_SECONDS))
                .cacheControl(CacheControl.noStore())
                .contentType(MediaType.parseMediaType(MEDIA_TYPE_WEBP))
                .body(new ByteArrayResource(PLACEHOLDER));
    }
}
