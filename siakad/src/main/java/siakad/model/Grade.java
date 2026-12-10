package siakad.model;

import java.util.Arrays;
import java.util.Optional;

public enum Grade {
    A(4.0), AB(3.5), B(3.0), BC(2.5), C(2.0), D(1.0), E(0.0);

    private final double weight;

    Grade(double weight) { this.weight = weight; }

    public double getWeight() { return weight; }

    public static Optional<Grade> fromCode(String code) {
        if (code == null || code.isBlank()) return Optional.empty();
        return Arrays.stream(values()).filter(grade -> grade.name().equals(code.trim())).findFirst();
    }

    public static boolean isValid(String code) {
        return code == null || code.isBlank() || fromCode(code).isPresent();
    }

    /** Ambang saran: A >= 85, AB >= 80, B >= 70, BC >= 65, C >= 55, D >= 40, selainnya E. */
    public static Grade suggestFromTaskAverage(double average) {
        if (average >= 85) return A;
        if (average >= 80) return AB;
        if (average >= 70) return B;
        if (average >= 65) return BC;
        if (average >= 55) return C;
        if (average >= 40) return D;
        return E;
    }
}
