package words.com.fileservicev2.configs;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.boot.autoconfigure.task.TaskExecutionAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.task.ThreadPoolTaskExecutorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.client.RestClient;
import words.com.fileservicev2.configs.props.*;

@Configuration
@EnableAsync
@EnableScheduling
@EnableConfigurationProperties({
        FileStorageProps.class,
        ImageUploadProps.class,
        AudioGenerationProps.class,
        SchedulersProps.class,
        FileValidationProps.class
})
public class MainConfig {
    public static final String FILE_VALIDATION_EXECUTOR = "fileValidationExecutor";
    private static final String BEARER_SCHEME = "bearerAuth";
    private static final String VALIDATION_THREAD_PREFIX = "file-validation-";

    @Bean(FILE_VALIDATION_EXECUTOR)
    public ThreadPoolTaskExecutor fileValidationExecutor(FileValidationProps props) {
        var executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(props.threads());
        executor.setMaxPoolSize(props.threads());
        executor.setQueueCapacity(props.queueCapacity());
        executor.setThreadNamePrefix(VALIDATION_THREAD_PREFIX);
        executor.setWaitForTasksToCompleteOnShutdown(true);
        return executor;
    }

    // Spring Boot backs off its own executor when another one exists, so the default one for plain @Async is
    // declared explicitly; otherwise schedulers would run on the validation pool.
    @Bean({TaskExecutionAutoConfiguration.APPLICATION_TASK_EXECUTOR_BEAN_NAME, "taskExecutor"})
    public ThreadPoolTaskExecutor applicationTaskExecutor(ThreadPoolTaskExecutorBuilder builder) {
        return builder.build();
    }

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
