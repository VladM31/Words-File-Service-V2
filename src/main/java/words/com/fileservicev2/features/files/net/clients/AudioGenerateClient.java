package words.com.fileservicev2.features.files.net.clients;

import words.com.fileservicev2.features.files.net.requests.TextToAudioRequest;
import words.com.fileservicev2.features.files.net.responds.TextToAudioRespond;

public interface AudioGenerateClient {

    TextToAudioRespond generate(TextToAudioRequest request);
}
