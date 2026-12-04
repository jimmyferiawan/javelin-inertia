package example.react;

/**
 * @param id    identifier
 * @param name  display name
 * @param email contact address
 */
public record User(long id, String name, String email) {

    User withName(String newName) {
        return new User(id, newName, email);
    }

    User withEmail(String newEmail) {
        return new User(id, name, newEmail);
    }
}

