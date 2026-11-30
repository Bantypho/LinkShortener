package core;

import infra.LinkRepository;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;

public class LinkService {
    private final LinkRepository repository;
    private final Duration ttl;
    private final int codeLength;
    private final SecureRandom random = new SecureRandom();

    private static final String CHARACTERS =
        "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    // Старый конструктор оставляем для совместимости с тестами
    public LinkService(LinkRepository repository, Duration ttl) {
        this(repository, ttl, 8);
    }

    // Новый конструктор с настройкой длины кода
    public LinkService(LinkRepository repository, Duration ttl, int codeLength) {
        if (codeLength < 1) {
            throw new IllegalArgumentException("Длина кода должна быть больше 0");
        }

        this.repository = repository;
        this.ttl = ttl;
        this.codeLength = codeLength;
    }

    public Link createLink(String url, String ownerId, int maxClicks) {
        if (maxClicks < 1) {
            throw new IllegalArgumentException("Лимит должен быть больше 0");
        }

        String code;
        do {
            code = generateCode();
        } while (repository.exists(code));

        LocalDateTime now = LocalDateTime.now();

        Link link = new Link(
            code, url, ownerId,
            now, now.plus(ttl), maxClicks
        );

        repository.save(link);
        return link;
    }

    private String generateCode() {
        StringBuilder code = new StringBuilder();

        for (int i = 0; i < codeLength; i++) {
            code.append(CHARACTERS.charAt(
                random.nextInt(CHARACTERS.length())));
        }

        return code.toString();
    }

    public Link getLinkForClick(String code) {
        Link link = repository.findByCode(code);

        if (link == null || link.isExpired()) {
            if (link != null) {
                repository.delete(code);
            }
            return null;
        }

        link.incrementClicks();
        return link;
    }

    public boolean editLimit(String code, String ownerId, int newLimit) {
        Link link = repository.findByCode(code);

        if (link == null
            || !link.getOwnerId().equals(ownerId)
            || newLimit < 1
            || newLimit < link.getClicks()) {
            return false;
        }

        link.setMaxClicks(newLimit);
        return true;
    }

    public boolean deleteLink(String code, String ownerId) {
        Link link = repository.findByCode(code);

        if (link == null || !link.getOwnerId().equals(ownerId)) {
            return false;
        }

        repository.delete(code);
        return true;
    }

    public java.util.Collection<Link> getLinksByOwner(String ownerId) {
        return repository.findAllByOwner(ownerId);
    }

    public void cleanExpiredLinks() {
        repository.findAll().removeIf(Link::isExpired);
    }
}
