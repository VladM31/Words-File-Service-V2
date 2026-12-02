package words.com.fileservicev2.features.files.main.mappers;

import org.springframework.stereotype.Component;
import ua.nure.words.gateway.userctx.Role;
import ua.nure.words.gateway.userctx.User;
import words.com.fileservicev2.features.files.db.searches.FileMetadataSearch;
import words.com.fileservicev2.features.files.main.enums.LogicalOperator;

import java.util.Collection;

@Component
public class FileMetadataSearchMapper {

    /**
     * Files with the given names that the user may read: the user's own and the ownerless ones;
     * administrators may read everything.
     */
    public FileMetadataSearch toAccessibleSearch(User user, Collection<String> fileNames) {
        var search = FileMetadataSearch.builder().fileNames(fileNames);

        if (user.role() != Role.ADMINISTRATION) {
            search.subSearch(FileMetadataSearch.builder()
                    .ownerId(user.id())
                    .hasOwnerId(false)
                    .logicalOperator(LogicalOperator.OR)
                    .build());
        }

        return search.build();
    }
}
