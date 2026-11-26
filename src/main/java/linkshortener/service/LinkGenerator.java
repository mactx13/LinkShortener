package linkshortener.service;

import java.security.SecureRandom;
import java.util.Set;

public class LinkGenerator {

    private static final String CHARACTERS =
            "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    private static final int ID_LENGTH = 6;

    private final SecureRandom random = new SecureRandom();

    public String generateUniqueId(Set<String> existingIds) {

        String id;

        do {
            id = generateId();
        } while (existingIds.contains(id));

        return id;
    }

    private String generateId() {

        StringBuilder result = new StringBuilder(ID_LENGTH);

        for (int i = 0; i < ID_LENGTH; i++) {
            int index = random.nextInt(CHARACTERS.length());
            result.append(CHARACTERS.charAt(index));
        }

        return result.toString();
    }
}

