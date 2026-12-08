package ro.unibuc.transitmate.timetable;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public record Departure(String lineNumber, String modeLabel, String direction, LocalTime time) {

    private static final DateTimeFormatter HOURS_AND_MINUTES = DateTimeFormatter.ofPattern("HH:mm");

    public String timeLabel() {
        return time.format(HOURS_AND_MINUTES);
    }
}
