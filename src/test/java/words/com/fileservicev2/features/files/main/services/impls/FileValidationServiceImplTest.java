package words.com.fileservicev2.features.files.main.services.impls;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.data.domain.Pageable;
import words.com.fileservicev2.configs.props.FileValidationProps;
import words.com.fileservicev2.features.files.db.daos.FileMetadataDao;
import words.com.fileservicev2.features.files.db.entities.FileMetadataEntity;
import words.com.fileservicev2.features.files.db.searches.FileMetadataSearch;
import words.com.fileservicev2.features.files.main.enums.FileDirectory;
import words.com.fileservicev2.features.files.main.enums.FileStatus;
import words.com.fileservicev2.features.files.main.exceptions.ImageUploadException;
import words.com.fileservicev2.features.files.main.mappers.FileDirectionMapper;
import words.com.fileservicev2.features.files.main.services.FileUploadStrategy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class FileValidationServiceImplTest {
    private static final String FILE_NAME = "1_abc.webp";
    private static final String ID = "file-id";
    private static final int MAX_ATTEMPTS = 3;

    @TempDir
    Path root;

    private Path tempDirectory;
    private Path finalDirectory;
    private FileMetadataDao dao;
    private FileUploadStrategy strategy;
    private FileValidationServiceImpl service;
    private FileMetadataEntity entity;

    @BeforeEach
    void setUp() throws IOException {
        tempDirectory = Files.createDirectories(root.resolve("temp"));
        finalDirectory = root.resolve("final");
        Files.writeString(tempDirectory.resolve(FILE_NAME), "image");

        dao = mock(FileMetadataDao.class);
        strategy = mock(FileUploadStrategy.class);
        when(strategy.canUpload(anyString())).thenReturn(true);

        var directionMapper = mock(FileDirectionMapper.class);
        when(directionMapper.getTempDirectoryPath(FileDirectory.IMAGE)).thenReturn(Optional.of(tempDirectory));
        when(directionMapper.getDirectoryPath(FileDirectory.IMAGE)).thenReturn(Optional.of(finalDirectory));

        entity = FileMetadataEntity.builder()
                .id(ID)
                .filename(FILE_NAME)
                .directory(FileDirectory.IMAGE)
                .status(FileStatus.VALIDATING)
                .validationAttempts(1)
                .build();
        when(dao.claim(ID)).thenReturn(true);
        when(dao.findBy(any(FileMetadataSearch.class))).thenReturn(List.of(entity));
        when(dao.findBy(any(FileMetadataSearch.class), any(Pageable.class)))
                .thenReturn(new org.springframework.data.domain.PageImpl<>(List.of(entity)));

        var props = new FileValidationProps(MAX_ATTEMPTS, 10, Duration.ofMinutes(10));
        service = new FileValidationServiceImpl(dao, directionMapper, props, List.of(strategy));
    }

    @Test
    void validFileIsMovedAndMarkedDone() {
        service.process();

        assertEquals(FileStatus.DONE, savedEntity().getStatus());
        assertFalse(Files.exists(tempDirectory.resolve(FILE_NAME)));
        assertTrue(Files.exists(finalDirectory.resolve(FILE_NAME)));
    }

    @Test
    void invalidFileIsRejectedAndRemoved() throws IOException {
        doThrow(new ImageUploadException("Image content is invalid.")).when(strategy).validate(any(Path.class));

        service.process();

        var saved = savedEntity();
        assertEquals(FileStatus.REJECTED, saved.getStatus());
        assertEquals("Image content is invalid.", saved.getRejectReason());
        assertFalse(Files.exists(tempDirectory.resolve(FILE_NAME)));
        assertFalse(Files.exists(finalDirectory.resolve(FILE_NAME)));
    }

    @Test
    void technicalErrorReturnsFileToPendingWhileAttemptsRemain() throws IOException {
        doThrow(new IllegalStateException("analyzer is down")).when(strategy).validate(any(Path.class));

        service.process();

        assertEquals(FileStatus.PENDING, savedEntity().getStatus());
        assertTrue(Files.exists(tempDirectory.resolve(FILE_NAME)));
    }

    @Test
    void technicalErrorFailsFileWhenAttemptsAreUsed() throws IOException {
        entity.setValidationAttempts(MAX_ATTEMPTS);
        doThrow(new IllegalStateException("analyzer is down")).when(strategy).validate(any(Path.class));

        service.process();

        assertEquals(FileStatus.FAILED, savedEntity().getStatus());
        assertFalse(Files.exists(tempDirectory.resolve(FILE_NAME)));
    }

    @Test
    void fileTakenByAnotherWorkerIsSkipped() throws IOException {
        when(dao.claim(ID)).thenReturn(false);

        service.process();

        verify(strategy, never()).validate(any(Path.class));
        verify(dao, never()).update(any());
        assertTrue(Files.exists(tempDirectory.resolve(FILE_NAME)));
    }

    @Test
    void processReleasesStaleFilesBeforeValidating() {
        service.process();

        verify(dao).releaseStale(any(), Mockito.eq(MAX_ATTEMPTS));
        verify(dao).claim(ID);
    }

    @Test
    void placeholderIsValidWebp() throws IOException {
        var mapper = new words.com.fileservicev2.features.files.api.mappers.DownloadRespondMapper();
        var respond = mapper.toResponseEntity(new words.com.fileservicev2.features.files.main.models.DownloadResult(
                null, "webp", FileStatus.PENDING));

        assertEquals(202, respond.getStatusCode().value());
        assertEquals("PENDING", respond.getHeaders().getFirst("X-File-Status"));
        assertEquals("10", respond.getHeaders().getFirst("Retry-After"));

        var bytes = ((org.springframework.core.io.ByteArrayResource) respond.getBody()).getByteArray();
        var image = javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(bytes));
        assertEquals(1, image.getWidth());
    }

    @SuppressWarnings("unchecked")
    private FileMetadataEntity savedEntity() {
        ArgumentCaptor<Collection<FileMetadataEntity>> captor = ArgumentCaptor.forClass(Collection.class);
        verify(dao).update(captor.capture());
        return captor.getValue().iterator().next();
    }
}
