package words.com.fileservicev2.features.files.api.mappers;

import org.springframework.stereotype.Component;
import words.com.fileservicev2.features.files.api.responds.UploadRespond;
import words.com.fileservicev2.features.files.main.models.UploadResult;


@Component
public class UploadRespondMapper {

    public UploadRespond toRespond(UploadResult result) {
        return new UploadRespond(result.fileName());
    }
}
