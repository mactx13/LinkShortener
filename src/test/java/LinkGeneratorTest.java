

import linkshortener.service.LinkGenerator;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class LinkGeneratorTest {

    @Test
    void shouldGenerateSixCharacterId() {

        LinkGenerator generator = new LinkGenerator();

        String id = generator.generateUniqueId(Set.of());

        assertEquals(6, id.length());
    }

    @Test
    void shouldGenerateUniqueIds() {

        LinkGenerator generator = new LinkGenerator();

        Set<String> existingIds = new HashSet<>();

        String firstId = generator.generateUniqueId(existingIds);
        existingIds.add(firstId);

        String secondId = generator.generateUniqueId(existingIds);

        assertNotEquals(firstId, secondId);
    }
}
