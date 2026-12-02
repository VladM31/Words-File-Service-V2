package words.com.fileservicev2.features.files.main.services.impls;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import words.com.fileservicev2.features.files.main.exceptions.ImageUploadException;
import words.com.fileservicev2.features.files.main.services.ImageContentAnalyzer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
class ImageContentValidator {
    private final List<ImageContentAnalyzer> imageContentAnalyzers;

    void validate(Path file, String format) throws IOException {
        var content = Files.readAllBytes(file);

        for (ImageContentAnalyzer imageContentAnalyzer : imageContentAnalyzers) {
            if (imageContentAnalyzer.isInvalid(content, format)) {
                log.warn("Image content is invalid according to analyzer: {}", imageContentAnalyzer.getName());
                throw new ImageUploadException("Image content is invalid.");
            }
        }
    }
}
