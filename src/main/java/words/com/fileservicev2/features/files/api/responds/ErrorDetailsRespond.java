package words.com.fileservicev2.features.files.api.responds;

public record ErrorDetailsRespond(
        String message,
        String exceptionName
) {
}
