package ro.unibuc.transitmate.route;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public record RouteOption(String lineNumber,
                          String modeLabel,
                          LocalTime departure,
                          LocalTime arrival,
                          int durationMinutes) {

    private static final DateTimeFormatter HOURS_AND_MINUTES = DateTimeFormatter.ofPattern("HH:mm");

    public String departureLabel() {
        return departure.format(HOURS_AND_MINUTES);
    }

    public String arrivalLabel() {
        return arrival.format(HOURS_AND_MINUTES);
    }
}
