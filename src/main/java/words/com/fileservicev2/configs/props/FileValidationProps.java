package words.com.fileservicev2.configs.props;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "file-validation")
public record FileValidationProps(
        int maxAttempts,
        int batchSize,
        Duration staleTimeout
) {
}
