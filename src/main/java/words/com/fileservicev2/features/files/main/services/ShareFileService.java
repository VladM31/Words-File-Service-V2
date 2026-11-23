package words.com.fileservicev2.features.files.main.services;

import words.com.fileservicev2.features.files.main.models.ImportOptions;
import words.com.fileservicev2.features.files.main.models.ShareOptions;
import words.com.fileservicev2.features.files.main.models.SharedResult;

public interface ShareFileService {

    SharedResult share(ShareOptions options);

    void importSharedFiles(ImportOptions options);
}
