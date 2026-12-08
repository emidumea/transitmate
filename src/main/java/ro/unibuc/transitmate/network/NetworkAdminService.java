package ro.unibuc.transitmate.network;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.unibuc.transitmate.network.NetworkViews.LineDetail;
import ro.unibuc.transitmate.network.NetworkViews.LineStopView;
import ro.unibuc.transitmate.network.NetworkViews.LineSummary;
import ro.unibuc.transitmate.network.NetworkViews.StopView;
import ro.unibuc.transitmate.network.NetworkViews.TripView;

import java.time.LocalTime;
import java.util.List;

/**
 * Administrarea retelei de transport de catre adminul operatorului (US-29).
 */
@Service
@Transactional
public class NetworkAdminService {

    private final StopRepository stopRepository;
    private final TransitLineRepository lineRepository;
    private final LineStopRepository lineStopRepository;

    public NetworkAdminService(StopRepository stopRepository,
                               TransitLineRepository lineRepository,
                               LineStopRepository lineStopRepository) {
        this.stopRepository = stopRepository;
        this.lineRepository = lineRepository;
        this.lineStopRepository = lineStopRepository;
    }

    @Transactional(readOnly = true)
    public List<StopView> stops() {
        return stopRepository.findAllByOrderByNameAsc().stream()
                .map(stop -> new StopView(stop.getId(), stop.getName()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LineSummary> lines() {
        return lineRepository.findAllByOrderByNumberAsc().stream()
                .map(line -> new LineSummary(line.getId(), line.getNumber(), line.getMode().getLabel(), line.getName(),
                        line.getStops().size(), line.getTrips().size()))
                .toList();
    }

    @Transactional(readOnly = true)
    public LineDetail line(Long lineId) {
        TransitLine line = findLine(lineId);
        List<LineStopView> stops = line.getStops().stream()
                .map(stop -> new LineStopView(stop.getStopIndex() + 1, stop.getStop().getName(), stop.getMinutesFromStart()))
                .toList();
        List<TripView> trips = line.getTrips().stream()
                .map(trip -> new TripView(trip.getId(), trip.getDepartureTime().toString(), trip.getDayType().getLabel()))
                .toList();
        return new LineDetail(line.getId(), line.getNumber(), line.getMode(), line.getName(), stops, trips);
    }

    public Long createStop(String name) {
        String cleanName = clean(name);
        if (stopRepository.existsByNameIgnoreCase(cleanName)) {
            throw new NetworkException(NetworkError.DUPLICATE_STOP);
        }
        return stopRepository.save(new Stop(cleanName)).getId();
    }

    public void renameStop(Long stopId, String name) {
        String cleanName = clean(name);
        Stop stop = findStop(stopId);
        if (!stop.getName().equalsIgnoreCase(cleanName) && stopRepository.existsByNameIgnoreCase(cleanName)) {
            throw new NetworkException(NetworkError.DUPLICATE_STOP);
        }
        stop.rename(cleanName);
    }

    public void deleteStop(Long stopId) {
        Stop stop = findStop(stopId);
        if (lineStopRepository.existsByStop_Id(stopId)) {
            throw new NetworkException(NetworkError.STOP_IN_USE);
        }
        stopRepository.delete(stop);
    }

    public Long createLine(String number, TransportMode mode, String name) {
        String cleanNumber = clean(number);
        if (lineRepository.existsByNumberIgnoreCase(cleanNumber)) {
            throw new NetworkException(NetworkError.DUPLICATE_LINE);
        }
        return lineRepository.save(new TransitLine(cleanNumber, mode, clean(name))).getId();
    }

    public void updateLine(Long lineId, TransportMode mode, String name) {
        findLine(lineId).update(mode, clean(name));
    }

    public void deleteLine(Long lineId) {
        lineRepository.delete(findLine(lineId));
    }

    public void addStopToLine(Long lineId, Long stopId, int minutesFromStart) {
        findLine(lineId).addStop(findStop(stopId), minutesFromStart);
    }

    public void removeLastStop(Long lineId) {
        findLine(lineId).removeLastStop();
    }

    public void addTrip(Long lineId, LocalTime departure, DayType dayType) {
        findLine(lineId).addTrip(departure, dayType);
    }

    public void deleteTrip(Long lineId, Long tripId) {
        findLine(lineId).removeTrip(tripId);
    }

    private TransitLine findLine(Long lineId) {
        return lineRepository.findById(lineId).orElseThrow(() -> new NetworkException(NetworkError.NOT_FOUND));
    }

    private Stop findStop(Long stopId) {
        return stopRepository.findById(stopId).orElseThrow(() -> new NetworkException(NetworkError.NOT_FOUND));
    }

    private static String clean(String value) {
        if (value == null || value.isBlank()) {
            throw new NetworkException(NetworkError.BLANK_NAME);
        }
        return value.trim();
    }
}
