package words.com.fileservicev2.features.files.api.mappers;

import org.springframework.stereotype.Component;
import words.backend.authmodule.net.models.User;
import words.com.fileservicev2.features.files.api.requests.AudioGenerationRequest;
import words.com.fileservicev2.features.files.main.models.AudioGenerationOptions;

@Component
public class AudioGenerationApiMapper {

    public AudioGenerationOptions toOptions(User user, AudioGenerationRequest request) {
        return new AudioGenerationOptions(
                request.text(),
                request.language(),
                user
        );
    }
}
