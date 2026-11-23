package words.com.fileservicev2.features.files.api.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ua.nure.words.gateway.userctx.User;
import words.com.fileservicev2.features.files.api.mappers.AudioGenerationRequestMapper;
import words.com.fileservicev2.features.files.api.mappers.UploadRespondMapper;
import words.com.fileservicev2.features.files.api.requests.AudioGenerationRequest;
import words.com.fileservicev2.features.files.api.responds.UploadRespond;
import words.com.fileservicev2.features.files.main.services.AudioGenerationService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/text-to-audio")
public class AudioGenerationController {
    private final AudioGenerationRequestMapper audioGenerationRequestMapper;
    private final UploadRespondMapper uploadRespondMapper;
    private final AudioGenerationService audioGenerationService;

    @PostMapping
    public UploadRespond generateAudio(
            @AuthenticationPrincipal(expression = "user") User user,
            @Valid @RequestBody AudioGenerationRequest request
    ) {
        var speech = audioGenerationRequestMapper.toSpeechText(user, request);
        var result = audioGenerationService.generate(speech);

        return uploadRespondMapper.toRespond(result);
    }
}
