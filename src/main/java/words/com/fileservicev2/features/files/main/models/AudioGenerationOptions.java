package words.com.fileservicev2.features.files.main.models;

import words.backend.authmodule.net.models.User;
import words.com.fileservicev2.features.files.main.enums.Language;

public record AudioGenerationOptions(
        String text,
        Language language,
        User user
) {
}
