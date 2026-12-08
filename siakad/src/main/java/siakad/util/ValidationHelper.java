package siakad.util;

import java.time.LocalTime;

public final class ValidationHelper {
    private ValidationHelper() { }

    public static boolean isNotBlank(String value) {
        return value != null && !value.isBlank();
    }

    public static boolean isValidNim(String nim) {
        return isNotBlank(nim) && nim.length() <= 15;
    }

    public static boolean isValidNip(String nip) {
        return isNotBlank(nip) && nip.length() <= 20;
    }

    public static boolean isValidCourseCode(String code) {
        return isNotBlank(code) && code.length() <= 10;
    }

    public static boolean isValidGrade(String grade) {
        return grade == null || switch (grade) {
            case "A", "AB", "B", "BC", "C", "D", "E" -> true;
            default -> false;
        };
    }

    public static boolean isValidInteger(String value) {
        if (!isNotBlank(value)) {
            return false;
        }
        try {
            Integer.parseInt(value.trim());
            return true;
        } catch (NumberFormatException exception) {
            return false;
        }
    }

    public static boolean isValidTimeRange(LocalTime start, LocalTime end) {
        return start != null && end != null && start.isBefore(end);
    }
}
