package words.com.fileservicev2.features.files.main.mappers;

import org.springframework.stereotype.Component;
import words.com.fileservicev2.features.files.main.models.AudioGenerationOptions;
import words.com.fileservicev2.features.files.net.requests.TextToAudioRequest;

@Component
public class AudioGeneratorMapper {

    public TextToAudioRequest toRequest(AudioGenerationOptions options) {
        return new TextToAudioRequest(
                options.text(),
                options.language()
        );

    }
}
