package words.com.fileservicev2.features.files.main.services.impls;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import words.com.fileservicev2.features.files.db.daos.FileMetadataDao;
import words.com.fileservicev2.features.files.db.entities.FileMetadataEntity;
import words.com.fileservicev2.features.files.db.searches.FileMetadataSearch;
import words.com.fileservicev2.features.files.main.enums.FileStatus;
import words.com.fileservicev2.features.files.main.mappers.FileMetadataMapper;
import words.com.fileservicev2.features.files.main.models.ImportFilter;
import words.com.fileservicev2.features.files.main.models.ShareLink;
import words.com.fileservicev2.features.files.main.models.SharedResult;
import words.com.fileservicev2.features.files.main.services.ShareFileService;
import words.com.fileservicev2.features.files.main.services.TokenGenerator;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
class ShareFileServiceImpl implements ShareFileService {
    private final TokenGenerator tokenGenerator;
    private final FileMetadataDao fileMetadataDao;
    private final FileMetadataMapper fileMetadataMapper;

    @Override
    public SharedResult share(ShareLink link) {
        if (CollectionUtils.isEmpty(link.filenames())) {
            return new SharedResult(Map.of(), OffsetDateTime.now());
        }

        var search = FileMetadataSearch.builder()
                .ownerId(link.user().id())
                .fileNames(link.filenames())
                .status(FileStatus.DONE)
                .build();
        var metadataEntities = fileMetadataDao.findBy(search);
        if (CollectionUtils.isEmpty(metadataEntities)) {
            return new SharedResult(Map.of(), OffsetDateTime.now());
        }

        var ttl = Duration.ofMinutes(link.minutes());
        var sharedData = new HashMap<String, String>();
        for (var metadata : metadataEntities) {
            sharedData.put(metadata.getFilename(), tokenGenerator.create(ttl, metadata.getFilename()));
        }

        return new SharedResult(sharedData, OffsetDateTime.now());
    }

    @Override
    public void importFiles(ImportFilter filter) {
        if (CollectionUtils.isEmpty(filter.tokens())) {
            return;
        }

        var entities = filter.tokens().stream()
                .map(tokenGenerator::parse)
                .filter(filename -> filename != null)
                .map(this::findByFilename)
                .flatMap(java.util.Optional::stream)
                .map(entity -> fileMetadataMapper.toImportedEntity(entity, filter.user()))
                .toList();

        fileMetadataDao.save(entities);
    }

    private java.util.Optional<FileMetadataEntity> findByFilename(String filename) {
        var search = FileMetadataSearch.builder()
                .fileName(filename)
                .status(FileStatus.DONE)
                .build();

        return fileMetadataDao.findBy(search, Pageable.ofSize(1))
                .stream()
                .findFirst();
    }
}
