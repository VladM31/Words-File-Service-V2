package words.com.fileservicev2.features.files.main.services;

import words.com.fileservicev2.features.files.main.models.DownloadOptions;
import words.com.fileservicev2.features.files.main.models.DownloadResult;

public interface DownloadService {

    DownloadResult downloadFile(DownloadOptions options);
}
