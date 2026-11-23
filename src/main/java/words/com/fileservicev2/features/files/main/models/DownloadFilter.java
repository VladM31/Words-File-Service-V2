package words.com.fileservicev2.features.files.main.models;

import lombok.Builder;
import ua.nure.words.gateway.userctx.User;

@Builder
public record DownloadFilter(
        User user,
        String fileName
) {
}
