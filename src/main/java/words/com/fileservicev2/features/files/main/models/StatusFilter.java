package words.com.fileservicev2.features.files.main.models;

import lombok.Builder;
import lombok.Singular;
import ua.nure.words.gateway.userctx.User;

import java.util.Collection;

@Builder
public record StatusFilter(
        User user,
        @Singular("fileName") Collection<String> fileNames
) {
}
