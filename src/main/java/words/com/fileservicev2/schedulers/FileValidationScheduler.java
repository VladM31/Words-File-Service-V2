package words.com.fileservicev2.schedulers;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import words.com.fileservicev2.configs.MainConfig;
import words.com.fileservicev2.features.files.main.services.FileValidationService;

@Service
@RequiredArgsConstructor
public class FileValidationScheduler {
    private final FileValidationService fileValidationService;

    @Async(MainConfig.FILE_VALIDATION_EXECUTOR)
    @Scheduled(cron = "${schedulers.validate-files-cron}")
    public void run() {
        fileValidationService.process();
    }
}
