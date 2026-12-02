package words.com.fileservicev2.features.files.api.mappers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import words.com.fileservicev2.features.files.api.responds.UploadRespond;
import words.com.fileservicev2.features.files.main.enums.FileStatus;
import words.com.fileservicev2.features.files.main.models.UploadResult;

@Component
public class UploadRespondMapper {

    public ResponseEntity<UploadRespond> toResponseEntity(UploadResult result) {
        var status = result.status() == FileStatus.DONE ? HttpStatus.OK : HttpStatus.ACCEPTED;

        return ResponseEntity.status(status).body(toRespond(result));
    }

    public UploadRespond toRespond(UploadResult result) {
        return new UploadRespond(result.fileName(), result.status().name());
    }
}
