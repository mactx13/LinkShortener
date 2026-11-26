
package linkshortener.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class StorageService {

    private static final Path STORAGE_PATH =
            Path.of("data", "storage.json");

    private final ObjectMapper mapper;

    public StorageService() {
        mapper = new ObjectMapper();

        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    public void save(StorageData data) {

        try {
            Files.createDirectories(STORAGE_PATH.getParent());

            mapper.writeValue(STORAGE_PATH.toFile(), data);

        } catch (IOException e) {
            throw new RuntimeException(
                    "Не удалось сохранить данные: " + e.getMessage(), e
            );
        }
    }

    public StorageData load() {

        if (Files.notExists(STORAGE_PATH)) {
            return new StorageData();
        }

        try {
            return mapper.readValue(
                    STORAGE_PATH.toFile(),
                    StorageData.class
            );

        } catch (IOException e) {
            throw new RuntimeException(
                    "Не удалось загрузить данные: " + e.getMessage(), e
            );
        }
    }
}
