package words.com.fileservicev2.configs;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.web.ServerProperties;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ShowServerUrl implements CommandLineRunner {
    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 8080;

    private final ServerProperties serverProperties;

    @Override
    public void run(String... args) {
        var address = serverProperties.getAddress();
        var host = address == null ? DEFAULT_HOST : address.getHostAddress();
        var port = serverProperties.getPort() == null ? DEFAULT_PORT : serverProperties.getPort();
        var contextPath = serverProperties.getServlet().getContextPath();

        log.info("\n\nServer url: http://{}:{}{}\n", host, port, contextPath == null ? "" : contextPath);
    }
}
