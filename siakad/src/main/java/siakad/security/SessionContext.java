package siakad.security;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicReference;
import siakad.db.DatabaseConnection;
import siakad.model.Role;
import siakad.model.UserSession;

public final class SessionContext {
    private static final AtomicReference<UserSession> ACTIVE_SESSION = new AtomicReference<>();
    private static final Set<UserSession> AUTHENTICATED_SESSIONS = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<UserSession> REVOKED_SESSIONS = Collections.newSetFromMap(new WeakHashMap<>());
    private static final ThreadLocal<Integer> AUTHENTICATION_DEPTH = ThreadLocal.withInitial(() -> 0);
    private static final ThreadLocal<Integer> SCOPED_CONNECTION_DEPTH = ThreadLocal.withInitial(() -> 0);

    private SessionContext() { }

    static synchronized void registerAuthenticatedSession(UserSession session) {
        if (session == null || ACTIVE_SESSION.get() != null || REVOKED_SESSIONS.contains(session)) {
            throw new SecurityException("Sesi autentikasi tidak valid.");
        }
        AUTHENTICATED_SESSIONS.add(session);
    }

    public static synchronized void activate(UserSession session) {
        if (session == null) throw new IllegalArgumentException("An authenticated session is required.");
        if (REVOKED_SESSIONS.contains(session)) {
            throw new SecurityException("Sesi yang sudah berakhir tidak dapat digunakan kembali.");
        }
        UserSession current = ACTIVE_SESSION.get();
        if (current == session) return;
        if (!AUTHENTICATED_SESSIONS.contains(session)) {
            throw new SecurityException("Sesi hanya dapat diaktifkan setelah autentikasi berhasil.");
        }
        if (!ACTIVE_SESSION.compareAndSet(null, session)) {
            throw new IllegalStateException("Another authenticated session is already active.");
        }
        AUTHENTICATED_SESSIONS.remove(session);
    }

    public static synchronized void clear(UserSession session) {
        if (session == null) return;
        ACTIVE_SESSION.compareAndSet(session, null);
        REVOKED_SESSIONS.add(session);
    }

    public static UserSession requireSession() {
        UserSession session = ACTIVE_SESSION.get();
        if (session == null) throw new SecurityException("Akses ditolak: sesi autentikasi tidak tersedia.");
        return session;
    }

    public static void requireAdmin() {
        if (requireSession().getRole() != Role.ADMIN) {
            throw new SecurityException("Akses ditolak: operasi ini hanya tersedia untuk Admin.");
        }
    }

    public static int requireStudentId() {
        UserSession session = requireSession();
        Integer studentId = session.getUser().getStudentId();
        if (session.getRole() != Role.MAHASISWA || studentId == null || studentId <= 0) {
            throw new SecurityException("Akses ditolak: identitas mahasiswa tidak valid.");
        }
        return studentId;
    }

    public static int requireLecturerId() {
        UserSession session = requireSession();
        Integer lecturerId = session.getUser().getLecturerId();
        if (session.getRole() != Role.DOSEN || lecturerId == null || lecturerId <= 0) {
            throw new SecurityException("Akses ditolak: identitas dosen tidak valid.");
        }
        return lecturerId;
    }

    static AuthenticationAccess beginAuthentication() {
        if (ACTIVE_SESSION.get() != null) {
            throw new SecurityException("Logout sebelum memulai autentikasi baru.");
        }
        int previousDepth = AUTHENTICATION_DEPTH.get();
        AUTHENTICATION_DEPTH.set(previousDepth + 1);
        return new AuthenticationAccess(previousDepth);
    }

    static void requireAuthentication() {
        if (AUTHENTICATION_DEPTH.get() <= 0 || ACTIVE_SESSION.get() != null) {
            throw new SecurityException("Akses autentikasi tidak tersedia.");
        }
    }

    static Connection openUserScopedConnection() throws SQLException {
        UserSession session = requireSession();
        if (session.getRole() == Role.ADMIN) return DatabaseConnection.getConnection();
        int previousDepth = SCOPED_CONNECTION_DEPTH.get();
        SCOPED_CONNECTION_DEPTH.set(previousDepth + 1);
        try {
            return DatabaseConnection.getConnection();
        } finally {
            if (previousDepth == 0) SCOPED_CONNECTION_DEPTH.remove();
            else SCOPED_CONNECTION_DEPTH.set(previousDepth);
        }
    }

    public static void requireDatabaseConnectionAccess() {
        if (AUTHENTICATION_DEPTH.get() > 0) return;
        UserSession session = ACTIVE_SESSION.get();
        if (session != null && session.getRole() == Role.ADMIN) return;
        if (SCOPED_CONNECTION_DEPTH.get() > 0) return;
        throw new SecurityException("Akses database ditolak tanpa konteks operasi yang diotorisasi.");
    }

    static final class AuthenticationAccess implements AutoCloseable {
        private final int previousDepth;
        private boolean closed;

        private AuthenticationAccess(int previousDepth) {
            this.previousDepth = previousDepth;
        }

        @Override
        public void close() {
            if (closed) return;
            if (previousDepth == 0) AUTHENTICATION_DEPTH.remove();
            else AUTHENTICATION_DEPTH.set(previousDepth);
            closed = true;
        }
    }
}
