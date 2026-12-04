package example.react;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory user store. Replace with a real repository in your own application.
 */
@Component
public class UserRepository {

    private final AtomicLong ids = new AtomicLong(0);
    private final List<User> users = new ArrayList<>();

    UserRepository() {
        create("Ada Lovelace", "ada@example.com");
        create("Grace Hopper", "grace@example.com");
        create("Alan Turing", "alan@example.com");
        create("Barbara Liskov", "barbara@example.com");
        create("Edsger Dijkstra", "edsger@example.com");
    }

    /**
     * @return every user, in insertion order
     */
    public synchronized List<User> findAll() {
        return List.copyOf(users);
    }

    /**
     * @param page   1-based page number
     * @param perPage page size
     * @return one page of users
     */
    public synchronized Page page(int page, int perPage) {
        int from = Math.min((page - 1) * perPage, users.size());
        int to = Math.min(from + perPage, users.size());
        int lastPage = Math.max(1, (int) Math.ceil(users.size() / (double) perPage));
        return new Page(List.copyOf(users.subList(from, to)), page, perPage, users.size(), lastPage);
    }

    public synchronized Optional<User> find(long id) {
        return users.stream().filter(user -> user.id() == id).findFirst();
    }

    public synchronized User create(String name, String email) {
        User user = new User(ids.incrementAndGet(), name, email);
        users.add(user);
        return user;
    }

    public synchronized Optional<User> update(long id, String name, String email) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).id() == id) {
                User updated = users.get(i).withName(name).withEmail(email);
                users.set(i, updated);
                return Optional.of(updated);
            }
        }
        return Optional.empty();
    }

    public synchronized boolean delete(long id) {
        return users.removeIf(user -> user.id() == id);
    }

    /**
     * @param data     users on this page
     * @param page     1-based page number
     * @param perPage  page size
     * @param total    total number of users
     * @param lastPage highest page number
     */
    public record Page(List<User> data, int page, int perPage, int total, int lastPage) {
    }
}



