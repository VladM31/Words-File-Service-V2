package words.com.fileservicev2.features.files.main.models;

import ua.nure.words.gateway.userctx.User;

import java.util.Collection;

public record ImportFilter(
        Collection<String> tokens,
        User user
) {
}
