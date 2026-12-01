package words.com.fileservicev2.features.files.db.daos.impls;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import words.com.fileservicev2.features.files.db.entities.FileMetadataEntity;
import words.com.fileservicev2.features.files.main.enums.FileStatus;

import java.time.OffsetDateTime;

interface FileMetadataRepository extends JpaRepository<FileMetadataEntity, String>,
        JpaSpecificationExecutor<FileMetadataEntity> {

    @Modifying
    @Query("""
            update FileMetadataEntity e
            set e.status = :to, e.updatedAt = :now, e.validationAttempts = e.validationAttempts + 1
            where e.id = :id and e.status = :from
            """)
    int claim(
            @Param("id") String id,
            @Param("from") FileStatus from,
            @Param("to") FileStatus to,
            @Param("now") OffsetDateTime now
    );

    @Modifying
    @Query("""
            update FileMetadataEntity e
            set e.status = :to, e.updatedAt = :now
            where e.status = :from and e.updatedAt < :before and e.validationAttempts < :maxAttempts
            """)
    void retryStale(
            @Param("from") FileStatus from,
            @Param("to") FileStatus to,
            @Param("before") OffsetDateTime before,
            @Param("maxAttempts") int maxAttempts,
            @Param("now") OffsetDateTime now
    );

    @Modifying
    @Query("""
            update FileMetadataEntity e
            set e.status = :to, e.updatedAt = :now
            where e.status = :from and e.updatedAt < :before and e.validationAttempts >= :maxAttempts
            """)
    void failStale(
            @Param("from") FileStatus from,
            @Param("to") FileStatus to,
            @Param("before") OffsetDateTime before,
            @Param("maxAttempts") int maxAttempts,
            @Param("now") OffsetDateTime now
    );
}
