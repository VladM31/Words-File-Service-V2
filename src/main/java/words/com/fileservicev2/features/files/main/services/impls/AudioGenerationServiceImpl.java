package words.com.fileservicev2.features.files.main.services.impls;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import words.com.fileservicev2.configs.props.FileStorageProps;
import words.com.fileservicev2.features.files.db.daos.FileMetadataDao;
import words.com.fileservicev2.features.files.main.mappers.AudioGeneratorMapper;
import words.com.fileservicev2.features.files.main.mappers.FileMetadataMapper;
import words.com.fileservicev2.features.files.main.models.SpeechText;
import words.com.fileservicev2.features.files.main.models.UploadResult;
import words.com.fileservicev2.features.files.main.services.AudioGenerationService;
import words.com.fileservicev2.features.files.main.services.FileNameGenerator;
import words.com.fileservicev2.features.files.net.clients.AudioGenerateClient;
import words.com.fileservicev2.features.shared.utils.AppUtils;
import words.com.fileservicev2.features.shared.utils.FileDeleteCloseable;
import ws.schild.jave.Encoder;
import ws.schild.jave.MultimediaObject;
import ws.schild.jave.encode.AudioAttributes;
import ws.schild.jave.encode.EncodingAttributes;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

@Slf4j
@Service
class AudioGenerationServiceImpl implements AudioGenerationService {
    private static final String WAV_EXTENSION = "wav";
    private static final String MP3_EXTENSION = "mp3";
    private static final String MP3_CODEC = "libmp3lame";
    private static final int MP3_BIT_RATE = 128_000;
    private static final int MP3_CHANNELS = 2;
    private static final int MP3_SAMPLING_RATE = 44_100;

    private final AudioGeneratorMapper audioGeneratorMapper;
    private final AudioGenerateClient audioGenerateClient;
    private final FileNameGenerator fileNameGenerator;
    private final FileMetadataDao fileMetadataDao;
    private final FileMetadataMapper fileMetadataMapper;
    private final Path directory;
    private final Path tempDirectory;

    AudioGenerationServiceImpl(
            FileStorageProps fileStorageProps,
            AudioGeneratorMapper audioGeneratorMapper,
            AudioGenerateClient audioGenerateClient,
            FileNameGenerator fileNameGenerator,
            FileMetadataDao fileMetadataDao,
            FileMetadataMapper fileMetadataMapper
    ) {
        this.audioGeneratorMapper = audioGeneratorMapper;
        this.audioGenerateClient = audioGenerateClient;
        this.fileNameGenerator = fileNameGenerator;
        this.fileMetadataDao = fileMetadataDao;
        this.fileMetadataMapper = fileMetadataMapper;
        this.directory = Path.of(AppUtils.getFilePrefixByOs() + fileStorageProps.audiosDirectory());
        this.tempDirectory = Path.of(AppUtils.getFilePrefixByOs() + fileStorageProps.tempAudiosDirectory());
    }

    @PostConstruct
    void init() throws IOException {
        Files.createDirectories(directory);
        Files.createDirectories(tempDirectory);
    }

    @Override
    public UploadResult generate(SpeechText speech) {
        var respond = audioGenerateClient.generate(audioGeneratorMapper.toRequest(speech));
        var content = WAV_EXTENSION.equals(respond.extension())
                ? convertWavToMp3(respond.content())
                : respond.content();

        var newFileName = fileNameGenerator.generate(speech.user().id()) + "." + MP3_EXTENSION;
        try {
            Files.write(directory.resolve(newFileName), content, StandardOpenOption.CREATE_NEW);
        } catch (IOException e) {
            throw new UncheckedIOException("Error creating output file", e);
        }

        var result = new UploadResult(newFileName);
        fileMetadataDao.save(fileMetadataMapper.toEntity(result, speech.user()));
        log.info("Audio generated: {}", newFileName);

        return result;
    }

    private byte[] convertWavToMp3(byte[] content) {
        if (content == null || content.length == 0) {
            throw new IllegalStateException("Failed to generate audio content");
        }

        try {
            var sourcePath = Files.createTempFile(tempDirectory, "source_", "." + WAV_EXTENSION);
            var targetPath = Files.createTempFile(tempDirectory, "audio_", "." + MP3_EXTENSION);
            try (var ignoredSource = new FileDeleteCloseable(sourcePath);
                 var ignoredTarget = new FileDeleteCloseable(targetPath)) {
                Files.write(sourcePath, content, StandardOpenOption.TRUNCATE_EXISTING);
                encode(sourcePath.toFile(), targetPath.toFile());
                return Files.readAllBytes(targetPath);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Error during audio conversion", e);
        }
    }

    private void encode(File source, File target) throws IOException {
        var audio = new AudioAttributes();
        audio.setCodec(MP3_CODEC);
        audio.setBitRate(MP3_BIT_RATE);
        audio.setChannels(MP3_CHANNELS);
        audio.setSamplingRate(MP3_SAMPLING_RATE);

        var attributes = new EncodingAttributes();
        attributes.setOutputFormat(MP3_EXTENSION);
        attributes.setAudioAttributes(audio);

        try {
            new Encoder().encode(new MultimediaObject(source), target, attributes);
        } catch (Exception e) {
            throw new IOException("Audio conversion failed: " + e.getMessage(), e);
        }
        log.info("Audio converted to {}", MP3_EXTENSION);
    }
}
