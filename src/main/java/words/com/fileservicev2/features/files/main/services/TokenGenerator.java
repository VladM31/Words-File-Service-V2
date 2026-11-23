package words.com.fileservicev2.features.files.main.services;

import java.time.Duration;

public interface TokenGenerator {

    String create(Duration ttl, String plaintext);

    String parse(String token);
}
