package words.com.fileservicev2.features.files.api.responds;

import org.springframework.lang.Nullable;

public record FileStatusRespond(
        String fileName,
        String status,
        @Nullable String reason
) {
}
