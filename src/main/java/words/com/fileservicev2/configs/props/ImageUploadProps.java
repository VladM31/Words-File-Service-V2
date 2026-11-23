package words.com.fileservicev2.configs.props;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "image-upload")
public record ImageUploadProps(
        int maxDimension,
        float validProbability
) {
}
