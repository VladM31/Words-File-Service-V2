package words.com.fileservicev2.features.files.api.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.web.ServerProperties;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequiredArgsConstructor
public class ActuatorController {
    private final ServerProperties serverProperties;

    @GetMapping("/actuator/info")
    public ResponseEntity<Void> redirectToExternal() {
        var headers = new HttpHeaders();
        headers.setLocation(URI.create(serverProperties.getServlet().getContextPath() + "/swagger-ui.html"));
        return new ResponseEntity<>(headers, HttpStatus.MOVED_PERMANENTLY);
    }
}
