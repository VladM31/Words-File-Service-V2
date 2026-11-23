package words.com.fileservicev2.features.files.net.clients.impls;

import org.springframework.context.annotation.Bean;
import words.com.fileservicev2.configs.props.AudioGenerationProps;
import words.com.fileservicev2.features.files.net.clients.AudioGenerateClient;

public class NetClientConfig {

    @Bean
    AudioGenerateClient aiAudioGenerateClient(AudioGenerationProps props) {
        return new AiAudioGenerateClient(props.url());
    }
}
