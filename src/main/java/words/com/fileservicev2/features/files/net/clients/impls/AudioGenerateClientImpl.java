package words.com.fileservicev2.features.files.net.clients.impls;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import words.com.fileservicev2.configs.props.AudioGenerationProps;
import words.com.fileservicev2.features.files.net.clients.AudioGenerateClient;
import words.com.fileservicev2.features.files.net.exceptions.AudioGenerateException;
import words.com.fileservicev2.features.files.net.mappers.TextToAudioReqMapper;
import words.com.fileservicev2.features.files.net.requests.TextToAudioRequest;
import words.com.fileservicev2.features.files.net.responds.TextToAudioRespond;

import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
class AudioGenerateClientImpl implements AudioGenerateClient {
    private static final String WAV_EXTENSION = "wav";

    private final RestClient restClient;
    private final AudioGenerationProps props;
    private final TextToAudioReqMapper reqMapper;

    @Override
    public TextToAudioRespond generate(TextToAudioRequest request) {
        var content = restClient.post()
                .uri(props.url())
                .contentType(MediaType.APPLICATION_JSON)
                .body(reqMapper.toBody(request))
                .retrieve()
                .onStatus(HttpStatusCode::isError, (req, res) -> {
                    var body = new String(res.getBody().readAllBytes(), StandardCharsets.UTF_8);
                    throw new AudioGenerateException("Audio generation failed: " + res.getStatusCode() + " " + body);
                })
                .body(byte[].class);

        if (content == null || content.length == 0) {
            throw new AudioGenerateException("Audio generation returned an empty body");
        }

        return new TextToAudioRespond(content, WAV_EXTENSION);
    }
}
