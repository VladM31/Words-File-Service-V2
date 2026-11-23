package words.com.fileservicev2.configs;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.client.RestClient;
import words.backend.authmodule.configs.WordSecurityMainConfig;
import words.com.fileservicev2.configs.props.AudioGenerationProps;
import words.com.fileservicev2.configs.props.FileStorageProps;
import words.com.fileservicev2.configs.props.ImageUploadProps;
import words.com.fileservicev2.configs.props.SchedulersProps;
import words.com.subscribevalidationmodule.configs.SubscriptionModulMainConfig;

@Configuration
@EnableAsync
@EnableScheduling
@EnableConfigurationProperties({
        FileStorageProps.class,
        ImageUploadProps.class,
        AudioGenerationProps.class,
        SchedulersProps.class
})
@Import({
        SubscriptionModulMainConfig.class,
        WordSecurityMainConfig.class
})
public class MainConfig {
    private static final String BEARER_SCHEME = "bearerAuth";

    @Bean
    public RestClient restClient(RestClient.Builder builder) {
        return builder.build();
    }

    @Bean
    public OpenAPI customOpenAPI() {
        var securityScheme = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT");

        return new OpenAPI()
                .info(new Info().title("File Service V2 API").version("1.0"))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_SCHEME))
                .components(new Components().addSecuritySchemes(BEARER_SCHEME, securityScheme));
    }
}
