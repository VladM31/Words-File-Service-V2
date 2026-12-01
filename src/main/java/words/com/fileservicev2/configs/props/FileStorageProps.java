package words.com.fileservicev2.configs.props;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "file-storage")
public record FileStorageProps(
        String imagesDirectory,
        String tempImagesDirectory,
        String audiosDirectory,
        String tempAudiosDirectory,
        String oujingzhouDirectory,
        String tokenKeyPath
) {
}
