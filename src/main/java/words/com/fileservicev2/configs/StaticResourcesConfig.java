package words.com.fileservicev2.configs;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class StaticResourcesConfig implements WebMvcConfigurer {
    private static final String IMAGES_PATTERN = "/images/**";
    private static final String IMAGES_LOCATION = "file:" + System.getProperty("user.dir") + "/images/";

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler(IMAGES_PATTERN)
                .addResourceLocations(IMAGES_LOCATION);
    }
}
