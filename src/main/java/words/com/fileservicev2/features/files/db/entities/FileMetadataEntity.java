package words.com.fileservicev2.features.files.db.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.lang.Nullable;
import words.com.fileservicev2.features.files.main.enums.CreationType;
import words.com.fileservicev2.features.files.main.enums.FileDirectory;

import java.time.OffsetDateTime;
import java.util.Objects;

@Getter
@Setter
@Entity
@Table(name = "file_metadata_entity")
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class FileMetadataEntity {
    @Id
    @Column(updatable = false)
    private String id;
    @Column(updatable = false)
    private String filename;
    @Nullable
    @Column(updatable = false)
    private String ownerId;
    @Column(updatable = false)
    private String extension;

    @Enumerated(EnumType.STRING)
    private FileDirectory directory;
    @Enumerated(EnumType.STRING)
    private CreationType creationType;

    @Column(columnDefinition = "bigint default 0")
    private long usageCount;
    @Column(updatable = false)
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    @Column(columnDefinition = "boolean default false")
    private boolean needDelete;
    @Nullable
    private OffsetDateTime deletedAt;

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof FileMetadataEntity other)) {
            return false;
        }
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
