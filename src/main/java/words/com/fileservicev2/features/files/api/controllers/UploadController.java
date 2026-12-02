package words.com.fileservicev2.features.files.api.controllers;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ua.nure.words.gateway.userctx.User;
import words.com.fileservicev2.features.files.api.mappers.UploadRespondMapper;
import words.com.fileservicev2.features.files.api.responds.UploadRespond;
import words.com.fileservicev2.features.files.main.services.UploadService;

import java.io.IOException;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/upload")
public class UploadController {
    private final UploadRespondMapper uploadRespondMapper;
    private final UploadService uploadService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UploadRespond> uploadFile(
            @AuthenticationPrincipal(expression = "user") User user,
            @Parameter(
                    description = "File to upload",
                    required = true,
                    schema = @Schema(type = "string", format = "binary")
            )
            @RequestPart("file") MultipartFile file
    ) throws IOException {
        return uploadRespondMapper.toResponseEntity(uploadService.upload(file, user));
    }

    @GetMapping("/supported-extensions")
    public List<String> getSupportedExtensions() {
        return uploadService.getSupportedExtensions();
    }
}
