package ro.unibuc.transitmate.timetable;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Calculeaza urmatoarele plecari dintr-o statie (US-09): ora de plecare a cursei de la capat
 * plus minutele pana la statie, doar cele care nu au trecut, sortate dupa ora.
 */
public final class DepartureCalculator {

    private DepartureCalculator() {
    }

    public static List<Departure> nextDepartures(List<ScheduledService> services, LocalTime now, int limit) {
        List<Departure> departures = new ArrayList<>();
        for (ScheduledService service : services) {
            for (LocalTime start : service.tripDepartures()) {
                LocalTime atStop = start.plusMinutes(service.minutesFromStart());
                boolean passesMidnight = atStop.isBefore(start);
                if (!passesMidnight && !atStop.isBefore(now)) {
                    departures.add(new Departure(service.lineNumber(), service.modeLabel(), service.direction(), atStop));
                }
            }
        }
        departures.sort(Comparator.comparing(Departure::time).thenComparing(Departure::lineNumber));
        return departures.size() > limit ? List.copyOf(departures.subList(0, limit)) : departures;
    }
}
