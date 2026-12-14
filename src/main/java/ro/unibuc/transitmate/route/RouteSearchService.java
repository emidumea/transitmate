package ro.unibuc.transitmate.route;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.unibuc.transitmate.network.DayType;
import ro.unibuc.transitmate.network.LineStop;
import ro.unibuc.transitmate.network.Stop;
import ro.unibuc.transitmate.network.StopRepository;
import ro.unibuc.transitmate.network.TransitLine;
import ro.unibuc.transitmate.network.TransitLineRepository;
import ro.unibuc.transitmate.network.Trip;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Cautarea de traseu direct (US-06): leaga paginile de DirectRouteFinder si de datele retelei.
 */
@Service
public class RouteSearchService {

    static final ZoneId ROMANIA = ZoneId.of("Europe/Bucharest");

    private final StopRepository stopRepository;
    private final TransitLineRepository lineRepository;
    private final Clock clock;
    private final DirectRouteFinder finder = new DirectRouteFinder();

    public RouteSearchService(StopRepository stopRepository, TransitLineRepository lineRepository, Clock clock) {
        this.stopRepository = stopRepository;
        this.lineRepository = lineRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<String> stopNames() {
        return stopRepository.findAllByOrderByNameAsc().stream().map(Stop::getName).toList();
    }

    @Transactional(readOnly = true)
    public RouteSearchResult search(String fromName, String toName, LocalTime time) {
        Stop from = findStop(fromName);
        Stop to = findStop(toName);
        if (from.getId().equals(to.getId())) {
            throw new RouteSearchException("Alege doua statii diferite.");
        }
        LocalDateTime now = LocalDateTime.now(clock.withZone(ROMANIA));
        LocalTime after = time != null ? time : now.toLocalTime();
        DayType dayType = DayType.of(now.toLocalDate());
        List<LineSchedule> schedules = lineRepository.findAll().stream()
                .map(line -> toSchedule(line, dayType))
                .toList();
        List<RouteOption> options = finder.find(schedules, from.getId(), to.getId(), after);
        return new RouteSearchResult(from.getName(), to.getName(),
                after.format(DateTimeFormatter.ofPattern("HH:mm")), dayType.getLabel(), options);
    }

    private Stop findStop(String name) {
        String cleanName = name == null ? "" : name.trim();
        return stopRepository.findByNameIgnoreCase(cleanName)
                .orElseThrow(() -> new RouteSearchException("Nu exista statia \"" + cleanName + "\"."));
    }

    private static LineSchedule toSchedule(TransitLine line, DayType dayType) {
        List<LineStop> route = line.getStops();
        return new LineSchedule(line.getNumber(), line.getMode().getLabel(),
                route.stream().map(lineStop -> lineStop.getStop().getId()).toList(),
                route.stream().map(LineStop::getMinutesFromStart).toList(),
                line.getTrips().stream()
                        .filter(trip -> trip.getDayType() == dayType)
                        .map(Trip::getDepartureTime)
                        .toList());
    }
}
