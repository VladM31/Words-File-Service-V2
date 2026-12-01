package words.com.fileservicev2.features.files.db.searches;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.Builder;
import lombok.Singular;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.util.CollectionUtils;
import words.com.fileservicev2.features.files.db.entities.FileMetadataEntity;
import words.com.fileservicev2.features.files.main.enums.CreationType;
import words.com.fileservicev2.features.files.main.enums.FileDirectory;
import words.com.fileservicev2.features.files.main.enums.FileStatus;
import words.com.fileservicev2.features.files.main.enums.LogicalOperator;
import words.com.fileservicev2.features.shared.utils.Range;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collection;

@Builder
public record FileMetadataSearch(
        @Singular(ignoreNullCollections = true) Collection<String> fileMetadataIds,
        @Singular(ignoreNullCollections = true) Collection<String> ownerIds,
        @Singular(ignoreNullCollections = true) Collection<String> fileNames,
        @Singular(ignoreNullCollections = true) Collection<String> extensions,
        @Singular(ignoreNullCollections = true) Collection<FileDirectory> directories,
        @Singular(ignoreNullCollections = true) Collection<CreationType> creationTypes,
        @Singular(ignoreNullCollections = true) Collection<FileStatus> statuses,

        @Nullable Range<Long> usageCount,
        @Nullable Range<OffsetDateTime> createdAt,
        @Nullable Range<OffsetDateTime> updatedAt,

        @Nullable Boolean hasOwnerId,
        @Nullable Boolean hasDeletedAt,
        @Nullable Boolean needDelete,

        @Singular("subSearch") Collection<FileMetadataSearch> subSearches,
        @Nullable LogicalOperator logicalOperator
) implements Specification<FileMetadataEntity> {

    @Override
    public Predicate toPredicate(@NonNull Root<FileMetadataEntity> root, CriteriaQuery<?> query, @NonNull CriteriaBuilder cb) {
        ArrayList<Predicate> predicates = new ArrayList<>();

        if (!CollectionUtils.isEmpty(fileMetadataIds)) {
            predicates.add(root.get("id").in(fileMetadataIds));
        }

        if (!CollectionUtils.isEmpty(ownerIds)) {
            predicates.add(root.get("ownerId").in(ownerIds));
        }

        if (!CollectionUtils.isEmpty(fileNames)) {
            predicates.add(root.get("filename").in(fileNames));
        }

        if (!CollectionUtils.isEmpty(extensions)) {
            predicates.add(root.get("extension").in(extensions));
        }

        if (!CollectionUtils.isEmpty(directories)) {
            predicates.add(root.get("directory").in(directories));
        }

        if (!CollectionUtils.isEmpty(creationTypes)) {
            predicates.add(root.get("creationType").in(creationTypes));
        }

        if (!CollectionUtils.isEmpty(statuses)) {
            predicates.add(root.get("status").in(statuses));
        }

        if (Range.hasFrom(usageCount)) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("usageCount"), Range.from(usageCount)));
        }
        if (Range.hasTo(usageCount)) {
            predicates.add(cb.lessThanOrEqualTo(root.get("usageCount"), Range.to(usageCount)));
        }

        if (Range.hasFrom(createdAt)) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), Range.from(createdAt)));
        }
        if (Range.hasTo(createdAt)) {
            predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), Range.to(createdAt)));
        }

        if (Range.hasFrom(updatedAt)) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("updatedAt"), Range.from(updatedAt)));
        }
        if (Range.hasTo(updatedAt)) {
            predicates.add(cb.lessThanOrEqualTo(root.get("updatedAt"), Range.to(updatedAt)));
        }

        if (Boolean.FALSE.equals(hasOwnerId)) {
            predicates.add(cb.isNull(root.get("ownerId")));
        }
        if (Boolean.TRUE.equals(hasOwnerId)) {
            predicates.add(cb.isNotNull(root.get("ownerId")));
        }

        if (Boolean.FALSE.equals(hasDeletedAt)) {
            predicates.add(cb.isNull(root.get("deletedAt")));
        }
        if (Boolean.TRUE.equals(hasDeletedAt)) {
            predicates.add(cb.isNotNull(root.get("deletedAt")));
        }

        if (needDelete != null) {
            predicates.add(cb.equal(root.get("needDelete"), needDelete));
        }

        if (!CollectionUtils.isEmpty(subSearches)) {
            for (FileMetadataSearch subSearch : subSearches) {
                Predicate subPredicate = subSearch.toPredicate(root, query, cb);
                if (subPredicate != null) {
                    predicates.add(subPredicate);
                }
            }
        }

        if (predicates.isEmpty()) {
            return null;
        }
        if (logicalOperator == LogicalOperator.OR) {
            return cb.or(predicates.toArray(new Predicate[0]));
        }

        return cb.and(predicates.toArray(new Predicate[0]));
    }
}
