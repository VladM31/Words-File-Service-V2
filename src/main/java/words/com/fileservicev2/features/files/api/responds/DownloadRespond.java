package words.com.fileservicev2.features.files.api.responds;

public record DownloadRespond(
        byte[] content,
        String extension
) {
}
