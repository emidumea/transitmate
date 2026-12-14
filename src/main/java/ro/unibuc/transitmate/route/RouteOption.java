package ro.unibuc.transitmate.route;

import java.time.LocalTime;

public record RouteOption(String lineNumber,
                          String modeLabel,
                          LocalTime departure,
                          LocalTime arrival,
                          int durationMinutes) {
}
