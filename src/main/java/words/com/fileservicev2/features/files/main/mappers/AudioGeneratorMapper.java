package words.com.fileservicev2.features.files.main.mappers;

import org.springframework.stereotype.Component;
import words.com.fileservicev2.features.files.main.models.SpeechText;
import words.com.fileservicev2.features.files.net.requests.TextToAudioRequest;

@Component
public class AudioGeneratorMapper {

    public TextToAudioRequest toRequest(SpeechText speech) {
        return new TextToAudioRequest(
                speech.text(),
                speech.language()
        );

    }
}
