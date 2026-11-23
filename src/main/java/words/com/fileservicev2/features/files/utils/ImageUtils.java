package words.com.fileservicev2.features.files.utils;

import net.coobird.thumbnailator.Thumbnails;

import java.awt.image.BufferedImage;
import java.io.IOException;

public final class ImageUtils {
    public static final String WEBP_FORMAT = "webp";

    private ImageUtils() {
    }

    public static BufferedImage resizeImage(BufferedImage originalImage, int maxDimension, Double outputQuality) throws IOException {
        int width = originalImage.getWidth();
        int height = originalImage.getHeight();

        if (width <= maxDimension && height <= maxDimension) {
            if (outputQuality == null) {
                return originalImage;
            }

            return Thumbnails.of(originalImage)
                    .scale(1)
                    .outputQuality(outputQuality)
                    .asBufferedImage();
        }

        double scalingFactor = Math.min((double) maxDimension / width, (double) maxDimension / height);
        var quality = outputQuality == null ? 1.0 : outputQuality;

        return Thumbnails.of(originalImage)
                .scale(scalingFactor)
                .outputQuality(quality)
                .asBufferedImage();
    }
}
