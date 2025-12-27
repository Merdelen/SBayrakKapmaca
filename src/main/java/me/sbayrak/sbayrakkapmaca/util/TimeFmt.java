package me.sbayrak.sbayrakkapmaca.util;

public final class TimeFmt {
    private TimeFmt() {
    }

    public static String mmss(int totalSeconds) {
        if (totalSeconds < 0) totalSeconds = 0;
        int m = totalSeconds / 60;
        int s = totalSeconds % 60;
        return (m < 10 ? "0" : "") + m + ":" + (s < 10 ? "0" : "") + s;
    }
}
