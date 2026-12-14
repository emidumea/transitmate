package ro.unibuc.transitmate.route;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Cauta trasee directe, fara schimbari, intre doua statii (US-06).
 */
public class DirectRouteFinder {

    public List<RouteOption> find(List<LineSchedule> lines, long fromStopId, long toStopId, LocalTime after) {
        List<RouteOption> options = new ArrayList<>();
        for (LineSchedule line : lines) {
            int fromIndex = line.stopIds().indexOf(fromStopId);
            int toIndex = line.stopIds().indexOf(toStopId);
            if (fromIndex < 0 || toIndex < 0 || fromIndex >= toIndex) {
                continue;
            }
            int fromMinutes = line.minutesFromStart().get(fromIndex);
            int toMinutes = line.minutesFromStart().get(toIndex);
            for (LocalTime start : line.departures()) {
                LocalTime departure = start.plusMinutes(fromMinutes);
                if (!departure.isBefore(after)) {
                    options.add(new RouteOption(line.lineNumber(), line.modeLabel(),
                            departure, start.plusMinutes(toMinutes), toMinutes - fromMinutes));
                    break;
                }
            }
        }
        return options;
    }
}
