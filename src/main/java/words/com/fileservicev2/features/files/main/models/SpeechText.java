package words.com.fileservicev2.features.files.main.models;

import ua.nure.words.gateway.userctx.User;
import words.com.fileservicev2.features.files.main.enums.Language;

public record SpeechText(
        String text,
        Language language,
        User user
) {
}
