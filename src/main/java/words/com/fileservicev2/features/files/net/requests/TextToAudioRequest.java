package words.com.fileservicev2.features.files.net.requests;

import words.com.fileservicev2.features.files.main.enums.Language;

public record TextToAudioRequest(
        String text,
        Language language
) {
}
