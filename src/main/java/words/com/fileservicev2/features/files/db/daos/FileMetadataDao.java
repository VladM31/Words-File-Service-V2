package words.com.fileservicev2.features.files.db.daos;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import words.com.fileservicev2.features.files.db.entities.FileMetadataEntity;
import words.com.fileservicev2.features.files.db.searches.FileMetadataSearch;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;

public interface FileMetadataDao {

    Page<FileMetadataEntity> findBy(FileMetadataSearch search, Pageable pageable);

    default List<FileMetadataEntity> findBy(FileMetadataSearch search) {
        return findBy(search, Pageable.unpaged()).getContent();
    }

    void save(Collection<FileMetadataEntity> entities);

    default void save(FileMetadataEntity entity) {
        save(List.of(entity));
    }

    void update(Collection<FileMetadataEntity> entities);

    /**
     * Atomically moves a PENDING file to VALIDATING and counts the attempt.
     *
     * @return true if this caller won the file, false if somebody else already took it
     */
    boolean claim(String id);

    /**
     * Returns VALIDATING files untouched since {@code before} to PENDING, or marks them FAILED
     * when they already used all attempts.
     */
    void releaseStale(OffsetDateTime before, int maxAttempts);
}
