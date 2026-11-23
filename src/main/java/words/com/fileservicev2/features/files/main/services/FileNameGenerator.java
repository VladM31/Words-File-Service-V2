package words.com.fileservicev2.features.files.main.services;


public interface FileNameGenerator {
    String generate();

    default String generate(String prefix) {
        return prefix + "_" + generate();
    }
}
