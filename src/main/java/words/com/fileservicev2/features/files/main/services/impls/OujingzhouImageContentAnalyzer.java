package words.com.fileservicev2.features.files.main.services.impls;

import com.oujingzhou.censor.ImageCensor;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import words.com.fileservicev2.configs.props.FileStorageProps;
import words.com.fileservicev2.configs.props.ImageUploadProps;
import words.com.fileservicev2.features.files.main.services.ImageContentAnalyzer;
import words.com.fileservicev2.features.shared.utils.AppUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
class OujingzhouImageContentAnalyzer implements ImageContentAnalyzer {
    private static final List<String> FORBIDDEN_CLASSES = List.of("Porn", "Hentai");
    // ImageCensor.close() unloads the shared 90 MB model, so one instance lives as long as the application
    // instead of reloading the model for every image
    private final ImageCensor censor = new ImageCensor();

    private final Path directory;
    private final float minPornProbability;

    OujingzhouImageContentAnalyzer(FileStorageProps fileStorageProps, ImageUploadProps imageUploadProps) {
        this.directory = Path.of(AppUtils.getFilePrefixByOs() + fileStorageProps.oujingzhouDirectory());
        this.minPornProbability = imageUploadProps.validProbability();
    }

    @Override
    public boolean isInvalid(byte[] imageBytes, String format) throws IOException {
        if (!Files.exists(directory)) {
            Files.createDirectories(directory);
        }
        File tempFile = File.createTempFile(AppUtils.getFilePrefixByOs() + "temp_image_", "." + format.toLowerCase(), directory.toFile());
        // Инициализация (модель загружается автоматически)
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(imageBytes);
        }

        try (AutoCloseable fileDelete = tempFile::delete) {

            // Предполагаем, что predict возвращает Map с вероятностями классов
            Map<String, Float> predictions = censor.predict(tempFile.getAbsolutePath());

            // Логика: если вероятность NSFW-классов > 0.5, то false (запрещённый)
            for (var forbiddenClass : FORBIDDEN_CLASSES) {
                if (predictions.getOrDefault(forbiddenClass, 0f) > minPornProbability) {
                    log.warn("Detected {}", forbiddenClass);
                    return true;
                }
            }

            return false;
        } catch (Exception e) {
            throw new IllegalStateException("Image content analysis failed", e);
        }
    }


    @Override
    public String getName() {
        return "Oujingzhou";
    }

    @PreDestroy
    void close() {
        censor.close();
    }
}
