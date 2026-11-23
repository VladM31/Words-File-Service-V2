package words.com.fileservicev2.features.files.main.services;

import words.com.fileservicev2.features.files.main.models.SpeechText;
import words.com.fileservicev2.features.files.main.models.UploadResult;

public interface AudioGenerationService {

    UploadResult generate(SpeechText speech);
}
