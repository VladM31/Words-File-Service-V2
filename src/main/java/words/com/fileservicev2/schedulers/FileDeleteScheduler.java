package words.com.fileservicev2.schedulers;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import words.com.fileservicev2.features.files.main.services.FileDeleteService;

@Service
@RequiredArgsConstructor
public class FileDeleteScheduler {
    private final FileDeleteService fileDeleteService;

    @Async
    @Scheduled(cron = "${schedulers.delete-files-cron}")
    public void run() {
        fileDeleteService.process();
    }
}
