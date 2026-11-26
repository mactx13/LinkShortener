


import linkshortener.model.ShortLink;
import linkshortener.service.LinkService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class LinkServiceTest {

    @Test
    void shouldCreateLink() {

        LinkService service = new LinkService();
        UUID userId = UUID.randomUUID();

        ShortLink link = service.createLink(
                "https://google.com",
                userId,
                10
        );

        assertNotNull(link);
        assertNotNull(link.getId());
        assertEquals("https://google.com", link.getOriginalUrl());
        assertEquals(userId, link.getUserId());
    }

    @Test
    void shouldReturnOnlyUserLinks() {

        LinkService service = new LinkService();

        UUID firstUser = UUID.randomUUID();
        UUID secondUser = UUID.randomUUID();

        service.createLink("https://google.com", firstUser, 10);
        service.createLink("https://yandex.ru", secondUser, 10);

        List<ShortLink> links = service.getUserLinks(firstUser);

        assertEquals(1, links.size());
        assertEquals(firstUser, links.get(0).getUserId());
    }

    @Test
    void shouldDeleteOwnLink() {

        LinkService service = new LinkService();
        UUID userId = UUID.randomUUID();

        ShortLink link = service.createLink(
                "https://google.com",
                userId,
                10
        );

        assertTrue(service.deleteLink(link.getId(), userId));
        assertTrue(service.getUserLinks(userId).isEmpty());
    }

    @Test
    void shouldNotDeleteAnotherUserLink() {

        LinkService service = new LinkService();

        UUID owner = UUID.randomUUID();
        UUID anotherUser = UUID.randomUUID();

        ShortLink link = service.createLink(
                "https://google.com",
                owner,
                10
        );

        assertFalse(service.deleteLink(link.getId(), anotherUser));
        assertEquals(1, service.getUserLinks(owner).size());
    }

    @Test
    void shouldNotCreateLinkWithInvalidClickLimit() {

        LinkService service = new LinkService();

        assertThrows(
                IllegalArgumentException.class,
                () -> service.createLink(
                        "https://google.com",
                        UUID.randomUUID(),
                        0
                )
        );
    }

    @Test
    void shouldResolveLink() {

        LinkService service = new LinkService();
        UUID userId = UUID.randomUUID();

        ShortLink link = service.createLink(
                "https://google.com",
                userId,
                10
        );

        var result = service.resolveLink(link.getId());

        assertTrue(result.isPresent());
        assertEquals("https://google.com", result.get());
        assertEquals(1, link.getClickCount());
    }

    @Test
    void shouldRejectLinkAfterClickLimitReached() {

        LinkService service = new LinkService();
        UUID userId = UUID.randomUUID();

        ShortLink link = service.createLink(
                "https://google.com",
                userId,
                2
        );

        assertTrue(service.resolveLink(link.getId()).isPresent());
        assertTrue(service.resolveLink(link.getId()).isPresent());

        assertTrue(service.resolveLink(link.getId()).isEmpty());

        assertEquals(2, link.getClickCount());
    }

    @Test
    void shouldRejectUnknownLink() {

        LinkService service = new LinkService();

        var result = service.resolveLink("unknown");

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldAcceptValidUrls() {

        LinkService linkService = new LinkService();
        UUID userId = UUID.randomUUID();

        ShortLink httpsLink = linkService.createLink(
                "https://google.com",
                userId,
                5
        );

        ShortLink httpLink = linkService.createLink(
                "http://example.com",
                userId,
                5
        );

        assertNotNull(httpsLink);
        assertNotNull(httpLink);
    }

    @Test
    void shouldRejectInvalidUrls() {

        LinkService linkService = new LinkService();
        UUID userId = UUID.randomUUID();

        assertThrows(
                IllegalArgumentException.class,
                () -> linkService.createLink("hello", userId, 5)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> linkService.createLink("ftp://example.com", userId, 5)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> linkService.createLink("", userId, 5)
        );
    }
    @Test
    void shouldGenerateDifferentIdsForDifferentUsers() {

        LinkService linkService = new LinkService();

        UUID userA = UUID.randomUUID();
        UUID userB = UUID.randomUUID();

        ShortLink linkA = linkService.createLink(
                "https://google.com",
                userA,
                10
        );

        ShortLink linkB = linkService.createLink(
                "https://google.com",
                userB,
                10
        );

        assertNotEquals(linkA.getId(), linkB.getId());

        assertEquals(userA, linkA.getUserId());
        assertEquals(userB, linkB.getUserId());
    }

}
