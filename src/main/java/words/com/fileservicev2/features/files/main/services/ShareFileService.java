package words.com.fileservicev2.features.files.main.services;

import words.com.fileservicev2.features.files.main.models.ImportFilter;
import words.com.fileservicev2.features.files.main.models.ShareLink;
import words.com.fileservicev2.features.files.main.models.SharedResult;

public interface ShareFileService {

    SharedResult share(ShareLink link);

    void importFiles(ImportFilter filter);
}
