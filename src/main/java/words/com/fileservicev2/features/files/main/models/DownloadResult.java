package words.com.fileservicev2.features.files.main.models;

public record DownloadResult(
        byte[] content,
        String extension
) {
}
