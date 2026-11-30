package core;

import infra.LinkRepository;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class LinkServiceTest {

    @Test
    void shouldCreateLink() {
        LinkService service = new LinkService(
                new LinkRepository(), Duration.ofHours(24));

        Link link = service.createLink(
                "https://google.com", "user-1", 5);

        assertNotNull(link);
        assertEquals("https://google.com", link.getOriginalUrl());
        assertEquals("user-1", link.getOwnerId());
        assertEquals(5, link.getMaxClicks());
    }

    @Test
    void shouldBlockClicksAfterLimit() {
        LinkService service = new LinkService(
                new LinkRepository(), Duration.ofHours(24));

        Link link = service.createLink(
                "https://google.com", "user-1", 2);

        assertNotNull(service.getLinkForClick(link.getShortCode()));
        assertNotNull(service.getLinkForClick(link.getShortCode()));
        assertNull(service.getLinkForClick(link.getShortCode()));
    }

    @Test
    void shouldAllowOwnerToEditLimit() {
        LinkService service = new LinkService(
                new LinkRepository(), Duration.ofHours(24));

        Link link = service.createLink(
                "https://google.com", "user-1", 5);

        assertTrue(service.editLimit(link.getShortCode(), "user-1", 10));
        assertEquals(10, link.getMaxClicks());
    }

    @Test
    void shouldRejectEditByAnotherUser() {
        LinkService service = new LinkService(
                new LinkRepository(), Duration.ofHours(24));

        Link link = service.createLink(
                "https://google.com", "user-1", 5);

        assertFalse(service.editLimit(link.getShortCode(), "user-2", 10));
    }

    @Test
    void shouldAllowOwnerToDeleteLink() {
        LinkRepository repository = new LinkRepository();
        LinkService service = new LinkService(repository, Duration.ofHours(24));

        Link link = service.createLink(
                "https://google.com", "user-1", 5);

        assertTrue(service.deleteLink(link.getShortCode(), "user-1"));
        assertNull(repository.findByCode(link.getShortCode()));
    }

    @Test
    void shouldRejectDeleteByAnotherUser() {
        LinkService service = new LinkService(
                new LinkRepository(), Duration.ofHours(24));

        Link link = service.createLink(
                "https://google.com", "user-1", 5);

        assertFalse(service.deleteLink(link.getShortCode(), "user-2"));
    }

    @Test
    void shouldRejectExpiredLink() {
        LinkService service = new LinkService(
                new LinkRepository(), Duration.ofSeconds(-1));

        Link link = service.createLink(
                "https://google.com", "user-1", 5);

        assertNull(service.getLinkForClick(link.getShortCode()));
    }

    @Test
    void shouldRejectZeroClickLimit() {
        LinkService service = new LinkService(
                new LinkRepository(), Duration.ofHours(24));

        assertThrows(IllegalArgumentException.class, () ->
                service.createLink("https://google.com", "user-1", 0));
    }
    @Test
    void shouldReturnNullForUnknownCode() {
        LinkService service = new LinkService(
            new LinkRepository(), Duration.ofHours(24));

        assertNull(service.getLinkForClick("unknown"));
    }

    @Test
    void shouldReturnOnlyOwnersLinks() {
        LinkService service = new LinkService(
            new LinkRepository(), Duration.ofHours(24));

        service.createLink("https://google.com", "user-1", 5);
        service.createLink("https://yandex.ru", "user-2", 5);

        assertEquals(1, service.getLinksByOwner("user-1").size());
    }

    @Test
    void shouldCountClicks() {
        LinkService service = new LinkService(
            new LinkRepository(), Duration.ofHours(24));

        Link link = service.createLink(
            "https://google.com", "user-1", 5);

        service.getLinkForClick(link.getShortCode());

        assertEquals(1, link.getClicks());
    }

    @Test
    void shouldRejectLimitBelowCurrentClicks() {
        LinkService service = new LinkService(
            new LinkRepository(), Duration.ofHours(24));

        Link link = service.createLink(
            "https://google.com", "user-1", 5);

        service.getLinkForClick(link.getShortCode());
        service.getLinkForClick(link.getShortCode());

        assertFalse(service.editLimit(link.getShortCode(), "user-1", 1));
    }

    @Test
    void shouldRejectZeroNewLimit() {
        LinkService service = new LinkService(
            new LinkRepository(), Duration.ofHours(24));

        Link link = service.createLink(
            "https://google.com", "user-1", 5);

        assertFalse(service.editLimit(link.getShortCode(), "user-1", 0));
    }

    @Test
    void shouldRejectDeleteOfMissingLink() {
        LinkService service = new LinkService(
            new LinkRepository(), Duration.ofHours(24));

        assertFalse(service.deleteLink("unknown", "user-1"));
    }

    @Test
    void shouldCleanExpiredLinks() {
        LinkRepository repository = new LinkRepository();
        LinkService service = new LinkService(repository, Duration.ofSeconds(-1));

        Link link = service.createLink(
            "https://google.com", "user-1", 5);

        service.cleanExpiredLinks();

        assertNull(repository.findByCode(link.getShortCode()));
    }
}
