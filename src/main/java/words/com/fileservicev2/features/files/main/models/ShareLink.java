package words.com.fileservicev2.features.files.main.models;

import ua.nure.words.gateway.userctx.User;

import java.util.Collection;

public record ShareLink(
        Collection<String> filenames,
        long minutes,
        User user
) {
}
