package words.com.fileservicev2.features.files.api.mappers;

import org.springframework.stereotype.Component;
import words.com.fileservicev2.features.files.api.responds.FileStatusRespond;
import words.com.fileservicev2.features.files.main.models.FileStatusView;

@Component
public class FileStatusRespondMapper {

    public FileStatusRespond toRespond(FileStatusView view) {
        return new FileStatusRespond(view.fileName(), view.status().name(), view.rejectReason());
    }
}
