package words.com.fileservicev2.features.files.main.models;

import words.backend.authmodule.net.models.User;

import java.util.Collection;

public record ImportOptions(
        Collection<String> tokens,
        User user
) {
}
