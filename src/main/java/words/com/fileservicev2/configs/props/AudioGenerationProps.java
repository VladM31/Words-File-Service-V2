package words.com.fileservicev2.configs.props;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "audio-generation")
public record AudioGenerationProps(
        String url
) {
}
