package words.com.fileservicev2.features.files.main.mappers;

import org.springframework.stereotype.Component;
import words.com.fileservicev2.configs.props.FileStorageProps;
import words.com.fileservicev2.features.files.main.enums.FileDirectory;
import words.com.fileservicev2.features.shared.utils.AppUtils;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Component
public class FileDirectionMapper {
    private final Map<FileDirectory, Path> fileDirectoryMap = new HashMap<>();

    public FileDirectionMapper(FileStorageProps props) {
        fileDirectoryMap.put(FileDirectory.IMAGE, Path.of(AppUtils.getFilePrefixByOs() + props.imagesDirectory()));
        fileDirectoryMap.put(FileDirectory.AUDIO, Path.of(AppUtils.getFilePrefixByOs() + props.audiosDirectory()));
    }

    public Optional<Path> getDirectoryPath(FileDirectory direction) {
        return Optional.ofNullable(fileDirectoryMap.get(direction));
    }
}
