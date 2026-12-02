package words.com.fileservicev2.features.files.api.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ua.nure.words.gateway.userctx.User;
import words.com.fileservicev2.features.files.api.mappers.FileStatusRespondMapper;
import words.com.fileservicev2.features.files.api.responds.FileStatusRespond;
import words.com.fileservicev2.features.files.main.models.StatusFilter;
import words.com.fileservicev2.features.files.main.services.FileStatusService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/status")
public class FileStatusController {
    private final FileStatusRespondMapper fileStatusRespondMapper;
    private final FileStatusService fileStatusService;

    @GetMapping
    public List<FileStatusRespond> getStatuses(
            @AuthenticationPrincipal(expression = "user") User user,
            @RequestParam List<String> fileNames
    ) {
        var filter = StatusFilter.builder()
                .user(user)
                .fileNames(fileNames)
                .build();

        return fileStatusService.findBy(filter).stream()
                .map(fileStatusRespondMapper::toRespond)
                .toList();
    }
}
