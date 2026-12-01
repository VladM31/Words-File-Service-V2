package words.com.fileservicev2.features.files.main.services.impls;

import com.madgag.gif.fmsware.AnimatedGifEncoder;
import com.madgag.gif.fmsware.GifDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import ua.nure.words.gateway.userctx.User;
import words.com.fileservicev2.configs.props.FileStorageProps;
import words.com.fileservicev2.configs.props.ImageUploadProps;
import words.com.fileservicev2.features.files.main.enums.FileDirectory;
import words.com.fileservicev2.features.files.main.enums.FileStatus;
import words.com.fileservicev2.features.files.main.exceptions.GifUploadException;
import words.com.fileservicev2.features.files.main.models.UploadResult;
import words.com.fileservicev2.features.files.main.services.FileNameGenerator;
import words.com.fileservicev2.features.files.main.services.FileUploadStrategy;
import words.com.fileservicev2.features.shared.utils.AppUtils;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

import static words.com.fileservicev2.features.files.utils.ImageUtils.resizeImage;

@Slf4j
@Component
class GifUploadStrategy implements FileUploadStrategy {
    private static final String SUPPORTED_EXTENSION = "gif";
    private static final Set<String> SUPPORTED_EXTENSIONS = Set.of(SUPPORTED_EXTENSION);

    private final int imageUploadMaxDimension;
    private final FileNameGenerator fileNameGenerator;
    private final Path tempDirectory;
    private final ImageContentValidator imageContentValidator;

    GifUploadStrategy(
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
        return fileName.endsWith(SUPPORTED_EXTENSION);
    }

    @Override
    public UploadResult upload(MultipartFile file, User user) throws IOException {
        var content = file.getInputStream().readAllBytes();

        var newFileName = user.id() + "_" + fileNameGenerator.generate() + "." + SUPPORTED_EXTENSION;
        Path outputPath = tempDirectory.resolve(newFileName);
        Files.createDirectories(tempDirectory);
        Files.createFile(outputPath);

        try {
            processAnimatedGif(new ByteArrayInputStream(content), outputPath);
        } catch (RuntimeException e) {
            Files.deleteIfExists(outputPath);
            throw e;
        }

        return new UploadResult(newFileName, FileStatus.PENDING);
    }

    @Override
    public void validate(Path file) throws IOException {
        imageContentValidator.validate(file, SUPPORTED_EXTENSION);
    }

    private void processAnimatedGif(InputStream inputStream, Path outputPath) {
        GifDecoder decoder = new GifDecoder();
        int status = decoder.read(inputStream);
        if (status != GifDecoder.STATUS_OK) {
            throw new GifUploadException("Failed to read GIF image");
        }

        AnimatedGifEncoder encoder = new AnimatedGifEncoder();
        try (FileOutputStream fos = new FileOutputStream(outputPath.toFile());
             AutoCloseable encoderCloseable = encoder::finish) {
            encoder.start(fos);
            encoder.setRepeat(decoder.getLoopCount());

            int frameCount = decoder.getFrameCount();

            for (int i = 0; i < frameCount; i++) {

                BufferedImage frame = decoder.getFrame(i);
                int delay = decoder.getDelay(i);

                // Изменяем размер кадра
                BufferedImage resizedFrame = resizeImage(frame, imageUploadMaxDimension, null);

                encoder.setDelay(delay);
                encoder.addFrame(resizedFrame);
            }
        } catch (Exception e) {
            throw new GifUploadException("Error while work with gif", e);
        }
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
