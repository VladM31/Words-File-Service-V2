package words.com.fileservicev2.features.files.api.mappers;

import org.springframework.stereotype.Component;
import words.backend.authmodule.net.models.User;
import words.com.fileservicev2.features.files.api.requests.AudioGenerationRequest;
import words.com.fileservicev2.features.files.main.models.SpeechText;

@Component
public class AudioGenerationRequestMapper {

    public SpeechText toSpeechText(User user, AudioGenerationRequest request) {
        return new SpeechText(
                request.text(),
                request.language(),
                user
        );
    }
}
