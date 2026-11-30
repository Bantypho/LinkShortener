
package infra;

import core.Link;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class LinkRepository {
    private final Map<String, Link> links = new HashMap<>();

    public void save(Link link) {
        links.put(link.getShortCode(), link);
    }

    public Link findByCode(String code) {
        return links.get(code);
    }

    public boolean exists(String code) {
        return links.containsKey(code);
    }

    public void delete(String code) {
        links.remove(code);
    }

    public Collection<Link> findAllByOwner(String ownerId) {
        return links.values().stream()
                .filter(link -> link.getOwnerId().equals(ownerId))
                .toList();
    }

    public Collection<Link> findAll() {
        return links.values();
    }
}
