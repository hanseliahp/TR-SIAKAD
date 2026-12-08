package siakad.viewmodel;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.Optional;
import siakad.dao.UserDAO;
import siakad.model.User;
import siakad.util.PasswordHasher;

public class UserViewModel {
    private final UserDAO userDAO = new UserDAO();

    public Optional<User> authenticateAdmin(String username, char[] password) throws SQLException {
        if (username == null || username.isBlank() || password == null || password.length == 0) {
            if (password != null) Arrays.fill(password, '\0');
            throw new IllegalArgumentException("Enter both username and password.");
        }
        try {
            Optional<User> match = userDAO.findByUsername(username.trim());
            if (match.isEmpty()) return Optional.empty();
            User user = match.get();
            if (!"ADMIN".equalsIgnoreCase(user.getRole())
                    || !PasswordHasher.verify(password, user.getPasswordHash())) {
                return Optional.empty();
            }
            if (PasswordHasher.isLegacySha256(user.getPasswordHash())) {
                String upgradedHash = PasswordHasher.hash(password);
                if (!userDAO.updatePasswordHash(user.getId(), user.getPasswordHash(), upgradedHash)) {
                    Optional<User> refreshed = userDAO.findByUsername(user.getUsername());
                    if (refreshed.isEmpty() || !"ADMIN".equalsIgnoreCase(refreshed.get().getRole())
                            || !PasswordHasher.verify(password, refreshed.get().getPasswordHash())) {
                        return Optional.empty();
                    }
                    return refreshed;
                }
                return Optional.of(new User(user.getId(), user.getUsername(), upgradedHash, user.getRole(),
                        user.getLecturerId(), user.getStudentId()));
            }
            return match;
        } finally {
            Arrays.fill(password, '\0');
        }
    }
}
