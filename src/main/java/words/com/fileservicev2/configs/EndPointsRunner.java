package words.com.fileservicev2.configs;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class EndPointsRunner implements CommandLineRunner {
    private final RequestMappingHandlerMapping requestMappingHandlerMapping;

    @Override
    public void run(String... args) {
        var message = requestMappingHandlerMapping
                .getHandlerMethods()
                .keySet()
                .stream()
                .map(rmi -> new WebMapDetails(
                        rmi.getMethodsCondition().getMethods().stream().findFirst().orElse(null),
                        rmi.getPatternValues().stream().findFirst().orElseThrow()
                ))
                .filter(webMapDetails -> webMapDetails.method() != null)
                .sorted()
                .map(details -> "%-6s %s".formatted(details.method(), details.path()))
                .collect(Collectors.joining("\n"));

        log.info("Endpoints:\n\n{}\n", message);
    }

    private record WebMapDetails(RequestMethod method, String path) implements Comparable<WebMapDetails> {
        @Override
        public int compareTo(WebMapDetails other) {
            var methodCompare = method.compareTo(other.method);
            if (methodCompare != 0) {
                return methodCompare;
            }

            return path.compareTo(other.path);
        }
    }
}
