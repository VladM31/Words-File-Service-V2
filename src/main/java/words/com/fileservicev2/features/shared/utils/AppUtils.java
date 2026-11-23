package words.com.fileservicev2.features.shared.utils;

public final class AppUtils {

    private AppUtils() {
    }

    public static boolean isWindows() {
        return System.getProperty("os.name").toLowerCase().contains("window");
    }

    public static String getFilePrefixByOs() {
        return isWindows() ? "" : "/";
    }
}
