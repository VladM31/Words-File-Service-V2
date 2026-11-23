package words.com.fileservicev2.features.files.main.services;

import words.com.fileservicev2.features.files.main.models.AudioGenerationOptions;
import words.com.fileservicev2.features.files.main.models.UploadResult;

public interface AudioGenerator {

    UploadResult generate(AudioGenerationOptions options);
}
