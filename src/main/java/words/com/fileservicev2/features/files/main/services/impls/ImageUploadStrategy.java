package words.com.fileservicev2.features.files.main.services.impls;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import words.backend.authmodule.net.models.User;
import words.com.fileservicev2.configs.props.FileStorageProps;
import words.com.fileservicev2.configs.props.ImageUploadProps;
import words.com.fileservicev2.features.files.main.enums.FileDirectory;
import words.com.fileservicev2.features.files.main.exceptions.ImageUploadException;
import words.com.fileservicev2.features.files.main.models.UploadResult;
import words.com.fileservicev2.features.files.main.services.FileNameGenerator;
import words.com.fileservicev2.features.files.main.services.FileUploadStrategy;
import words.com.fileservicev2.features.files.main.services.ImageContentAnalyzer;
import words.com.fileservicev2.features.files.utils.ImageUtils;
import words.com.fileservicev2.features.shared.utils.AppUtils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static words.com.fileservicev2.features.files.utils.ImageUtils.resizeImage;

@Slf4j
@Component
class ImageUploadStrategy implements FileUploadStrategy {
    private static final String OUTPUT_FORMAT = ImageUtils.WEBP_FORMAT;
    private static final double OUTPUT_QUALITY = 0.75;
    private static final Set<String> SUPPORTED_EXTENSIONS = Set.of("jpg", "jpeg", "png", OUTPUT_FORMAT);

    private final int imageUploadMaxDimension;
    private final FileNameGenerator fileNameGenerator;
    private final Path directory;
    private final List<ImageContentAnalyzer> imageContentAnalyzers;

    ImageUploadStrategy(
            ImageUploadProps imageUploadProps,
            FileStorageProps fileStorageProps,
            FileNameGenerator fileNameGenerator,
            List<ImageContentAnalyzer> imageContentAnalyzers
    ) {
        this.imageUploadMaxDimension = imageUploadProps.maxDimension();
        this.fileNameGenerator = fileNameGenerator;
        this.directory = Path.of(AppUtils.getFilePrefixByOs() + fileStorageProps.imagesDirectory());
        this.imageContentAnalyzers = imageContentAnalyzers;
    }

    @Override
    public boolean canUpload(String fileName) {
        return SUPPORTED_EXTENSIONS.stream().anyMatch(fileName::endsWith);
    }

    @Override
    public UploadResult upload(MultipartFile file, User user) throws IOException {
        BufferedImage image = ImageIO.read(file.getInputStream());
        if (image == null) {
            throw new ImageUploadException("Invalid image file.");
        }
        BufferedImage resizedImage = resizeImage(image, imageUploadMaxDimension, OUTPUT_QUALITY);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(resizedImage, OUTPUT_FORMAT, baos);

        for (ImageContentAnalyzer imageContentAnalyzer : imageContentAnalyzers) {
            if (imageContentAnalyzer.isInvalid(baos.toByteArray(), OUTPUT_FORMAT)) {
                log.warn("Image content is invalid according to analyzer: {}", imageContentAnalyzer.getName());
                throw new ImageUploadException("Image content is invalid.");
            }
        }

        var newFileName = user.id() + "_" + fileNameGenerator.generate() + "." + OUTPUT_FORMAT;
        Path outputPath = directory.resolve(newFileName);
        if (!Files.exists(outputPath.getParent())) {
            Files.createDirectories(outputPath.getParent());
        }
        Files.createFile(outputPath);

        ImageIO.write(resizedImage, OUTPUT_FORMAT, outputPath.toFile());

        return new UploadResult(newFileName);
    }

    @Override
    public Set<String> getSupportedExtensions() {
        return SUPPORTED_EXTENSIONS;
    }

    @Override
    public FileDirectory getFileDirectory() {
        return FileDirectory.IMAGE;
    }

}
