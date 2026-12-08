package siakad.util;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class FormatHelper {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private FormatHelper() { }

    public static String formatTime(LocalTime time) {
        return time == null ? "-" : TIME_FORMAT.format(time);
    }

    public static String formatCredits(int credits) {
        return credits + " SKS";
    }
}
