package ro.unibuc.transitmate.route;

import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Cauta trasee directe, fara schimbari, intre doua statii (US-06).
 */
public class DirectRouteFinder {

    static final int MAX_OPTIONS = 3;

    private static final Comparator<RouteOption> EARLIEST_ARRIVAL =
            Comparator.comparing(RouteOption::arrival).thenComparing(RouteOption::departure);

    public List<RouteOption> find(List<LineSchedule> lines, long fromStopId, long toStopId, LocalTime after) {
        if (fromStopId == toStopId) {
            throw new IllegalArgumentException("Statia de plecare si destinatia trebuie sa fie diferite");
        }
        return lines.stream()
                .map(line -> nextTripOn(line, fromStopId, toStopId, after))
                .flatMap(Optional::stream)
                .sorted(EARLIEST_ARRIVAL)
                .limit(MAX_OPTIONS)
                .toList();
    }

    private static Optional<RouteOption> nextTripOn(LineSchedule line, long fromStopId, long toStopId, LocalTime after) {
        int fromIndex = line.stopIds().indexOf(fromStopId);
        int toIndex = line.stopIds().indexOf(toStopId);
        boolean servesBothInThisDirection = fromIndex >= 0 && toIndex >= 0 && fromIndex < toIndex;
        if (!servesBothInThisDirection) {
            return Optional.empty();
        }
        int fromMinutes = line.minutesFromStart().get(fromIndex);
        int toMinutes = line.minutesFromStart().get(toIndex);
        return line.departures().stream()
                .filter(start -> !start.plusMinutes(fromMinutes).isBefore(after))
                .findFirst()
                .map(start -> new RouteOption(line.lineNumber(), line.modeLabel(),
                        start.plusMinutes(fromMinutes), start.plusMinutes(toMinutes), toMinutes - fromMinutes));
    }
}
