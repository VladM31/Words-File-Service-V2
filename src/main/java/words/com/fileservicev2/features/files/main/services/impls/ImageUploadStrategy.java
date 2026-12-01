package words.com.fileservicev2.features.files.main.services.impls;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import ua.nure.words.gateway.userctx.User;
import words.com.fileservicev2.configs.props.FileStorageProps;
import words.com.fileservicev2.configs.props.ImageUploadProps;
import words.com.fileservicev2.features.files.main.enums.FileDirectory;
import words.com.fileservicev2.features.files.main.enums.FileStatus;
import words.com.fileservicev2.features.files.main.exceptions.ImageUploadException;
import words.com.fileservicev2.features.files.main.models.UploadResult;
import words.com.fileservicev2.features.files.main.services.FileNameGenerator;
import words.com.fileservicev2.features.files.main.services.FileUploadStrategy;
import words.com.fileservicev2.features.files.utils.ImageUtils;
import words.com.fileservicev2.features.shared.utils.AppUtils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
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
    private final Path tempDirectory;
    private final ImageContentValidator imageContentValidator;

    ImageUploadStrategy(
            ImageUploadProps imageUploadProps,
            FileStorageProps fileStorageProps,
            FileNameGenerator fileNameGenerator,
            ImageContentValidator imageContentValidator
    ) {
        this.imageUploadMaxDimension = imageUploadProps.maxDimension();
        this.fileNameGenerator = fileNameGenerator;
        this.tempDirectory = Path.of(AppUtils.getFilePrefixByOs() + fileStorageProps.tempImagesDirectory());
        this.imageContentValidator = imageContentValidator;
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

        var newFileName = user.id() + "_" + fileNameGenerator.generate() + "." + OUTPUT_FORMAT;
        Path outputPath = tempDirectory.resolve(newFileName);
        Files.createDirectories(tempDirectory);
        Files.createFile(outputPath);

        ImageIO.write(resizedImage, OUTPUT_FORMAT, outputPath.toFile());

        return new UploadResult(newFileName, FileStatus.PENDING);
    }

    @Override
    public void validate(Path file) throws IOException {
        imageContentValidator.validate(file, OUTPUT_FORMAT);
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
