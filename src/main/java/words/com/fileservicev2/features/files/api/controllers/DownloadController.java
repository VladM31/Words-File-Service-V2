package words.com.fileservicev2.features.files.api.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ua.nure.words.gateway.userctx.User;
import words.com.fileservicev2.features.files.api.mappers.DownloadRespondMapper;
import words.com.fileservicev2.features.files.main.models.DownloadFilter;
import words.com.fileservicev2.features.files.main.services.DownloadService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/download")
public class DownloadController {
    private final DownloadRespondMapper downloadRespondMapper;
    private final DownloadService downloadService;

    @GetMapping("/{fileName}")
    public ResponseEntity<Resource> download(
            @AuthenticationPrincipal(expression = "user") User user,
            @PathVariable String fileName
    ) {
        var filter = DownloadFilter.builder()
                .user(user)
                .fileName(fileName)
                .build();

        return downloadRespondMapper.toResponseEntity(downloadService.download(filter));
    }
}
