package words.com.fileservicev2.features.files.main.services.impls;

import org.springframework.context.annotation.Bean;
import words.com.fileservicev2.configs.props.FileStorageProps;
import words.com.fileservicev2.configs.props.ImageUploadProps;
import words.com.fileservicev2.features.files.db.daos.FileMetadataDao;
import words.com.fileservicev2.features.files.main.mappers.AudioGeneratorMapper;
import words.com.fileservicev2.features.files.main.mappers.FileDirectionMapper;
import words.com.fileservicev2.features.files.main.mappers.FileMetadataMapper;
import words.com.fileservicev2.features.files.main.services.*;
import words.com.fileservicev2.features.files.net.clients.AudioGenerateClient;
import words.com.fileservicev2.features.shared.utils.AppUtils;

import java.io.IOException;
import java.nio.file.Path;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Random;

public class DomainServiceConfig {

    @Bean
    FileNameGenerator uuidFileNameGenerator() {
        return new UuidFileNameGenerator(new Random());
    }

    @Bean
    UploadService imageUploadService(
            ImageUploadProps imageUploadProps,
            FileStorageProps fileStorageProps,
            FileNameGenerator fileNameGenerator,
            List<ImageContentAnalyzer> imageContentAnalyzers
    ) {
        Path directory = Path.of(AppUtils.getFilePrefixByOs() + fileStorageProps.imagesDirectory());
        return new ImageUploadService(imageUploadProps.maxDimension(), fileNameGenerator, directory, imageContentAnalyzers);
    }

    @Bean
    UploadService gifUploadService(
            ImageUploadProps imageUploadProps,
            FileStorageProps fileStorageProps,
            FileNameGenerator fileNameGenerator,
            List<ImageContentAnalyzer> imageContentAnalyzers
    ) {
        Path directory = Path.of(AppUtils.getFilePrefixByOs() + fileStorageProps.imagesDirectory());
        return new GifUploadService(imageUploadProps.maxDimension(), fileNameGenerator, directory, imageContentAnalyzers);
    }

    @Bean
    UploadService mp3UploadService(
            FileStorageProps fileStorageProps,
            FileNameGenerator fileNameGenerator
    ) {
        Path directory = Path.of(AppUtils.getFilePrefixByOs() + fileStorageProps.audiosDirectory());
        Path tempDirectory = Path.of(AppUtils.getFilePrefixByOs() + fileStorageProps.tempAudiosDirectory());
        return new Mp3UploadService(fileNameGenerator, directory, tempDirectory);
    }

    @Bean
    ImageContentAnalyzer oujingzhouImageContentAnalyzer(
            FileStorageProps fileStorageProps,
            ImageUploadProps imageUploadProps
    ) {
        Path directory = Path.of(AppUtils.getFilePrefixByOs() + fileStorageProps.oujingzhouDirectory());
        return new OujingzhouImageContentAnalyzer(directory, imageUploadProps.validProbability());
    }

    @Bean
    UploadService walUploadService(
            FileStorageProps fileStorageProps,
            FileNameGenerator fileNameGenerator
    ) {
        Path directory = Path.of(AppUtils.getFilePrefixByOs() + fileStorageProps.audiosDirectory());
        Path tempDirectory = Path.of(AppUtils.getFilePrefixByOs() + fileStorageProps.tempAudiosDirectory());
        return new WavUploadService(fileNameGenerator, directory, tempDirectory);
    }

    @Bean
    UploadManager uploadManagerImpl(
            List<UploadService> uploadServices,
            FileMetadataDao fileMetadataDao,
            FileMetadataMapper fileMetadataMapper
    ) {
        return new UploadManagerImpl(uploadServices, fileMetadataDao, fileMetadataMapper);
    }

    @Bean
    DownloadService downloadService(
            FileMetadataDao fileMetadataDao,
            FileDirectionMapper fileDirectionMapper
    ) {
        return new DownloadServiceImpl(fileMetadataDao, fileDirectionMapper);
    }

    @Bean
    TokenGenerator tokenGeneratorImpl(
            FileStorageProps fileStorageProps
    ) throws IOException, NoSuchAlgorithmException {
        Path tokenKey = Path.of(AppUtils.getFilePrefixByOs() + fileStorageProps.tokenKeyPath());
        return new TokenGeneratorImpl(tokenKey);
    }

    @Bean
    ShareFileService shareFileServiceImpl(
            TokenGenerator tokenGenerator,
            FileMetadataDao fileMetadataDao,
            FileMetadataMapper fileMetadataMapper
    ) {
        return new ShareFileServiceImpl(
                tokenGenerator,
                fileMetadataDao,
                fileMetadataMapper
        );
    }

    @Bean
    AudioGenerator audioGeneratorImpl(
            FileStorageProps fileStorageProps,
            AudioGeneratorMapper audioGeneratorMapper,
            AudioGenerateClient audioGenerateClient,
            FileNameGenerator fileNameGenerator,
            FileMetadataDao fileMetadataDao,
            FileMetadataMapper fileMetadataMapper
    ) {
        Path directory = Path.of(AppUtils.getFilePrefixByOs() + fileStorageProps.audiosDirectory());
        Path tempDirectory = Path.of(AppUtils.getFilePrefixByOs() + fileStorageProps.tempAudiosDirectory());
        return new AudioGeneratorImpl(
                audioGeneratorMapper,
                audioGenerateClient,
                fileNameGenerator,
                directory,
                tempDirectory,
                fileMetadataDao,
                fileMetadataMapper
        );
    }

    @Bean
    FileDeleteService fileDeleteService(
            FileMetadataDao fileMetadataDao,
            FileDirectionMapper fileDirectionMapper
    ) {
        return new FileDeleteServiceImpl(fileMetadataDao, fileDirectionMapper);
    }
}
