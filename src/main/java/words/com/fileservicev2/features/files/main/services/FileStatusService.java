package words.com.fileservicev2.features.files.main.services;

import words.com.fileservicev2.features.files.main.models.FileStatusView;
import words.com.fileservicev2.features.files.main.models.StatusFilter;

import java.util.List;

public interface FileStatusService {

    List<FileStatusView> findBy(StatusFilter filter);
}
