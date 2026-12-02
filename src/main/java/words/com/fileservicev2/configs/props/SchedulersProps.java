package words.com.fileservicev2.configs.props;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "schedulers")
public record SchedulersProps(
        String deleteFilesCron,
        String validateFilesCron
) {
}
