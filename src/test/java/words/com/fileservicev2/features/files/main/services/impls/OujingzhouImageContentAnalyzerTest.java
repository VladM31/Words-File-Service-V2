package words.com.fileservicev2.features.files.main.services.impls;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import words.com.fileservicev2.configs.props.FileStorageProps;
import words.com.fileservicev2.configs.props.ImageUploadProps;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class OujingzhouImageContentAnalyzerTest {
    private static final int IMAGE_SIZE = 64;
    private static final float VALID_PROBABILITY = 0.45f;

    @TempDir
    Path directory;

    @Test
    void analyzesSeveralImagesWithOneLoadedModelAndCleansUp() throws IOException {
        var storage = new FileStorageProps(null, null, null, null, directory.toString(), null);
        var analyzer = new OujingzhouImageContentAnalyzer(storage, new ImageUploadProps(1280, VALID_PROBABILITY));

        try {
            assertFalse(analyzer.isInvalid(png(), "png"));
            assertFalse(analyzer.isInvalid(png(), "png"));
        } finally {
            analyzer.close();
        }

        try (var files = Files.list(directory)) {
            assertEquals(0, files.count());
        }
    }

    private byte[] png() throws IOException {
        var out = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(IMAGE_SIZE, IMAGE_SIZE, BufferedImage.TYPE_INT_RGB), "png", out);
        return out.toByteArray();
    }
}
