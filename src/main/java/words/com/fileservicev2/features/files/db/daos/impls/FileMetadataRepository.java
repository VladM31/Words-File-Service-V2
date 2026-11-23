package words.com.fileservicev2.features.files.db.daos.impls;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import words.com.fileservicev2.features.files.db.entities.FileMetadataEntity;

interface FileMetadataRepository extends JpaRepository<FileMetadataEntity, String>,
        JpaSpecificationExecutor<FileMetadataEntity> {
}
