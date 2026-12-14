package ro.unibuc.transitmate.route;

import java.time.LocalTime;
import java.util.List;

/**
 * Traseul si cursele unei linii pentru o zi: statiile in ordine, minutele fiecarei statii
 * de la capat si orele de plecare de la capat.
 */
public record LineSchedule(String lineNumber,
                           String modeLabel,
                           List<Long> stopIds,
                           List<Integer> minutesFromStart,
                           List<LocalTime> departures) {
}
