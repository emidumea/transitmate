package ro.unibuc.transitmate.timetable;

import java.util.List;

public record StopTimetable(Long stopId,
                            String stopName,
                            String dayTypeLabel,
                            String nowLabel,
                            List<LineOption> lines,
                            Long selectedLine,
                            List<Departure> departures) {

    public record LineOption(Long id, String label) {
    }
}
