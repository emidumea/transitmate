package ro.unibuc.transitmate.timetable;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.unibuc.transitmate.network.DayType;
import ro.unibuc.transitmate.network.LineStop;
import ro.unibuc.transitmate.network.LineStopRepository;
import ro.unibuc.transitmate.network.NetworkError;
import ro.unibuc.transitmate.network.NetworkException;
import ro.unibuc.transitmate.network.NetworkViews.StopView;
import ro.unibuc.transitmate.network.Stop;
import ro.unibuc.transitmate.network.StopRepository;
import ro.unibuc.transitmate.network.TransitLine;
import ro.unibuc.transitmate.network.Trip;
import ro.unibuc.transitmate.timetable.StopTimetable.LineOption;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

/**
 * Orarul unei statii (US-09): urmatoarele 10 plecari, in ora Romaniei, cu filtrare pe linie.
 */
@Service
public class TimetableService {

    static final ZoneId ROMANIA = ZoneId.of("Europe/Bucharest");
    static final int DEPARTURES_SHOWN = 10;

    private final StopRepository stopRepository;
    private final LineStopRepository lineStopRepository;
    private final Clock clock;

    public TimetableService(StopRepository stopRepository, LineStopRepository lineStopRepository, Clock clock) {
        this.stopRepository = stopRepository;
        this.lineStopRepository = lineStopRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<StopView> stops() {
        return stopRepository.findAllByOrderByNameAsc().stream()
                .map(stop -> new StopView(stop.getId(), stop.getName()))
                .toList();
    }

    @Transactional(readOnly = true)
    public StopTimetable timetable(Long stopId, Long lineFilter) {
        Stop stop = stopRepository.findById(stopId)
                .orElseThrow(() -> new NetworkException(NetworkError.NOT_FOUND));
        LocalDateTime now = LocalDateTime.now(clock.withZone(ROMANIA));
        DayType dayType = DayType.of(now.toLocalDate());
        List<LineStop> linesAtStop = lineStopRepository.findByStop_Id(stopId);

        List<LineOption> options = linesAtStop.stream()
                .map(LineStop::getLine)
                .sorted(Comparator.comparing(TransitLine::getNumber))
                .map(line -> new LineOption(line.getId(), line.getNumber() + " (" + line.getMode().getLabel() + ")"))
                .toList();

        List<ScheduledService> services = linesAtStop.stream()
                .filter(lineStop -> lineFilter == null || lineFilter.equals(lineStop.getLine().getId()))
                .filter(lineStop -> !isLastStop(lineStop))
                .map(lineStop -> toService(lineStop, dayType))
                .toList();

        return new StopTimetable(stop.getId(), stop.getName(), dayType.getLabel(),
                now.toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm")),
                options, lineFilter,
                DepartureCalculator.nextDepartures(services, now.toLocalTime(), DEPARTURES_SHOWN));
    }

    private static boolean isLastStop(LineStop lineStop) {
        return lineStop.getStopIndex() == lineStop.getLine().getStops().size() - 1;
    }

    private static ScheduledService toService(LineStop lineStop, DayType dayType) {
        TransitLine line = lineStop.getLine();
        List<LineStop> route = line.getStops();
        String direction = route.get(route.size() - 1).getStop().getName();
        return new ScheduledService(line.getNumber(), line.getMode().getLabel(), direction,
                lineStop.getMinutesFromStart(),
                line.getTrips().stream()
                        .filter(trip -> trip.getDayType() == dayType)
                        .map(Trip::getDepartureTime)
                        .toList());
    }
}
