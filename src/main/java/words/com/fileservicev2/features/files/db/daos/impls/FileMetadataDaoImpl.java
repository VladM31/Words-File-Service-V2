package words.com.fileservicev2.features.files.db.daos.impls;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import words.com.fileservicev2.features.files.db.daos.FileMetadataDao;
import words.com.fileservicev2.features.files.db.entities.FileMetadataEntity;
import words.com.fileservicev2.features.files.db.searches.FileMetadataSearch;
import words.com.fileservicev2.features.files.main.enums.FileStatus;

import java.time.OffsetDateTime;
import java.util.Collection;

@Service
@RequiredArgsConstructor
class FileMetadataDaoImpl implements FileMetadataDao {
    private final FileMetadataRepository repository;

    @Override
    @Transactional(readOnly = true)
    public Page<FileMetadataEntity> findBy(FileMetadataSearch search, Pageable pageable) {
        return repository.findAll(search, pageable);
    }

    @Override
    @Transactional
    public void save(Collection<FileMetadataEntity> entities) {
        if (entities.isEmpty()) {
            return;
        }
        repository.saveAll(entities);
    }

    @Override
    @Transactional
    public void update(Collection<FileMetadataEntity> entities) {
        if (entities.isEmpty()) {
            return;
        }
        repository.saveAll(entities);
    }

    @Override
    @Transactional
    public boolean claim(String id) {
        return repository.claim(id, FileStatus.PENDING, FileStatus.VALIDATING, OffsetDateTime.now()) > 0;
    }

    @Override
    @Transactional
    public void releaseStale(OffsetDateTime before, int maxAttempts) {
        var now = OffsetDateTime.now();
        repository.retryStale(FileStatus.VALIDATING, FileStatus.PENDING, before, maxAttempts, now);
        repository.failStale(FileStatus.VALIDATING, FileStatus.FAILED, before, maxAttempts, now);
    }
}
