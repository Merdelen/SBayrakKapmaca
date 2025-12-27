package me.sbayrak.sbayrakkapmaca.schedule;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Set;

public record ScheduleEntry(Set<DayOfWeek> days, Set<LocalTime> times, int durationMinutes) { }
