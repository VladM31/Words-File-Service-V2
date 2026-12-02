package words.com.fileservicev2.features.files.main.services.impls;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import words.com.fileservicev2.features.files.db.daos.FileMetadataDao;
import words.com.fileservicev2.features.files.main.mappers.FileMetadataSearchMapper;
import words.com.fileservicev2.features.files.main.models.FileStatusView;
import words.com.fileservicev2.features.files.main.models.StatusFilter;
import words.com.fileservicev2.features.files.main.services.FileStatusService;

import java.util.List;

@Service
@RequiredArgsConstructor
class FileStatusServiceImpl implements FileStatusService {
    private final FileMetadataDao fileMetadataDao;
    private final FileMetadataSearchMapper fileMetadataSearchMapper;

    @Override
    public List<FileStatusView> findBy(StatusFilter filter) {
        if (CollectionUtils.isEmpty(filter.fileNames())) {
            return List.of();
        }

        var search = fileMetadataSearchMapper.toAccessibleSearch(filter.user(), filter.fileNames());

        return fileMetadataDao.findBy(search).stream()
                .map(entity -> new FileStatusView(entity.getFilename(), entity.getStatus(), entity.getRejectReason()))
                .toList();
    }
}
