package words.com.fileservicev2.features.files.net.mappers;

import org.springframework.stereotype.Component;
import words.com.fileservicev2.features.files.main.enums.Language;
import words.com.fileservicev2.features.files.net.requests.TextToAudioRequest;

import java.util.Map;

@Component
public class TextToAudioReqMapper {
    private static final String DEFAULT_MODEL = "tts-1";
    private static final Map<Language, String> MODEL_BY_LANGUAGE = Map.of(
            Language.ENGLISH, DEFAULT_MODEL,
            Language.CZECH, "voice-cz-model.onnx",
            Language.POLISH, "pl_PL-gosia-medium.onnx",
            Language.GERMAN, "voice-de-eva_k-x-low",
            Language.FRENCH, "voice-fr-siwis-low",
            Language.UKRAINIAN, "voice-uk-lada-x-low"
    );

    public Map<String, String> toBody(TextToAudioRequest request) {
        return Map.of(
                "model", MODEL_BY_LANGUAGE.getOrDefault(request.language(), DEFAULT_MODEL),
                "input", request.text()
        );
    }
}
