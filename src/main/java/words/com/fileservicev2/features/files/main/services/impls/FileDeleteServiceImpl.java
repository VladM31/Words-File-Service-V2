package words.com.fileservicev2.features.files.main.services.impls;

import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import words.com.fileservicev2.features.files.db.daos.FileMetadataDao;
import words.com.fileservicev2.features.files.db.entities.FileMetadataEntity;
import words.com.fileservicev2.features.files.db.searches.FileMetadataSearch;
import words.com.fileservicev2.features.files.main.mappers.FileDirectionMapper;
import words.com.fileservicev2.features.files.main.services.FileDeleteService;

import java.nio.file.Files;
import java.time.OffsetDateTime;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
@Service
@RequiredArgsConstructor
class FileDeleteServiceImpl implements FileDeleteService {
    private static final int DELETE_THREADS = 4;

    private final ExecutorService executorService = Executors.newFixedThreadPool(DELETE_THREADS);
    private final FileMetadataDao fileMetadataDao;
    private final FileDirectionMapper fileDirectionMapper;

    @Override
    public void process() {
        var search = FileMetadataSearch.builder()
                .needDelete(true)
                .hasDeletedAt(false)
                .build();
        var entities = fileMetadataDao.findBy(search);
        if (entities.isEmpty()) {
            return;
        }

        deleteFiles(entities);
        fileMetadataDao.update(entities);
        log.info("Deleted {} files", entities.size());
    }

    @PreDestroy
    void shutdown() {
        executorService.shutdown();
    }

    private void deleteFiles(Iterable<FileMetadataEntity> entities) {
        var futures = new java.util.ArrayList<CompletableFuture<Void>>();
        for (var entity : entities) {
            futures.add(CompletableFuture.runAsync(() -> deleteFile(entity), executorService));
        }
        CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).join();
    }

    private void deleteFile(FileMetadataEntity metadataEntity) {
        try {
            var directory = fileDirectionMapper.getDirectoryPath(metadataEntity.getDirectory())
                    .orElseThrow(() -> new IllegalStateException("Invalid directory for file: " + metadataEntity.getDirectory()));

            Files.deleteIfExists(directory.resolve(metadataEntity.getFilename()));
            metadataEntity.setDeletedAt(OffsetDateTime.now());
        } catch (Exception e) {
            log.error("Error during file deletion: {}", metadataEntity.getFilename(), e);
        }
    }
}
