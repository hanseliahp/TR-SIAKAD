package siakad.model;

public enum Role {
    ADMIN,
    DOSEN,
    MAHASISWA;

    public static Role fromDatabase(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Peran pengguna dari basis data wajib diisi.");
        }
        return switch (value.trim()) {
            case "ADMIN" -> ADMIN;
            case "DOSEN" -> DOSEN;
            case "MAHASISWA" -> MAHASISWA;
            default -> throw new IllegalArgumentException(
                    "Peran pengguna dari basis data tidak dikenal: " + value);
        };
    }

    public String toDatabaseValue() {
        return switch (this) {
            case ADMIN -> "ADMIN";
            case DOSEN -> "DOSEN";
            case MAHASISWA -> "MAHASISWA";
        };
    }
}
