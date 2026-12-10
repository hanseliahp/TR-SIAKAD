package siakad.model;

import java.time.LocalDateTime;

public final class UserSession {
    private final User user;
    private final Role role;
    private final String displayName;
    private final LocalDateTime loginAt;

    public UserSession(User user, Role role, String displayName, LocalDateTime loginAt) {
        if (user == null) {
            throw new IllegalArgumentException("Akun pengguna wajib diisi.");
        }
        if (role == null) {
            throw new IllegalArgumentException("Peran session wajib diisi.");
        }
        if (displayName == null || displayName.isBlank()) {
            throw new IllegalArgumentException("Nama tampilan wajib diisi.");
        }
        if (loginAt == null) {
            throw new IllegalArgumentException("Waktu login wajib diisi.");
        }
        if (Role.fromDatabase(user.getRole()) != role) {
            throw new IllegalArgumentException("Peran session tidak sesuai dengan akun pengguna.");
        }

        this.user = user;
        this.role = role;
        this.displayName = displayName.trim();
        this.loginAt = loginAt;
    }

    public User getUser() { return user; }
    public Role getRole() { return role; }
    public String getDisplayName() { return displayName; }
    public LocalDateTime getLoginAt() { return loginAt; }
}
