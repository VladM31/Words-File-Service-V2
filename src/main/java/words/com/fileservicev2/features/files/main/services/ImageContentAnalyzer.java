package words.com.fileservicev2.features.files.main.services;

import java.io.IOException;

public interface ImageContentAnalyzer {

    boolean isInvalid(byte[] imageBytes, String format) throws IOException;

    String getName();
}
