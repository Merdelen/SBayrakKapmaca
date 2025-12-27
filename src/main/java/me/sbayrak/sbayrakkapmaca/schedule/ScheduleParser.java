package me.sbayrak.sbayrakkapmaca.schedule;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public final class ScheduleParser {
    private static final DateTimeFormatter TF = DateTimeFormatter.ofPattern("HH:mm");

    public static ScheduleEntry parse(List<String> daysTr, List<String> times, int durationMinutes) {
        Set<DayOfWeek> d = new HashSet<>();
        for (String s : daysTr) {
            DayOfWeek dow = trToDow(s);
            if (dow != null) d.add(dow);
        }
        Set<LocalTime> t = new HashSet<>();
        for (String s : times) {
            try { t.add(LocalTime.parse(s.trim(), TF)); } catch (Exception ignored) { }
        }
        return new ScheduleEntry(Collections.unmodifiableSet(d), Collections.unmodifiableSet(t), Math.max(1, durationMinutes));
    }

    private static DayOfWeek trToDow(String raw) {
        if (raw == null) return null;
        String s = raw.trim().toUpperCase(Locale.ROOT)
                .replace("İ", "I").replace("İ", "I")
                .replace("Ş", "S").replace("Ç", "C").replace("Ğ", "G").replace("Ü", "U").replace("Ö", "O");
        return switch (s) {
            case "PAZARTESI" -> DayOfWeek.MONDAY;
            case "SALI" -> DayOfWeek.TUESDAY;
            case "CARSAMBA" -> DayOfWeek.WEDNESDAY;
            case "PERSEMBE" -> DayOfWeek.THURSDAY;
            case "CUMA" -> DayOfWeek.FRIDAY;
            case "CUMARTESI" -> DayOfWeek.SATURDAY;
            case "PAZAR" -> DayOfWeek.SUNDAY;
            default -> null;
        };
    }
}
