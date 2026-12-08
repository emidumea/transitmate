package ro.unibuc.transitmate.timetable;

import java.time.LocalTime;
import java.util.List;

/**
 * O linie care opreste intr-o statie: dupa cate minute de la capat ajunge acolo
 * si la ce ore pleaca de la capat cursele din ziua respectiva.
 */
public record ScheduledService(String lineNumber,
                               String modeLabel,
                               String direction,
                               int minutesFromStart,
                               List<LocalTime> tripDepartures) {
}
