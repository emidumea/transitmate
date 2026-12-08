package ro.unibuc.transitmate.network;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "transit_lines")
public class TransitLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String number;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TransportMode mode;

    @Column(nullable = false, length = 120)
    private String name;

    @OneToMany(mappedBy = "line", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("stopIndex ASC")
    private List<LineStop> stops = new ArrayList<>();

    @OneToMany(mappedBy = "line", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("departureTime ASC")
    private List<Trip> trips = new ArrayList<>();

    protected TransitLine() {
        // cerut de JPA
    }

    public TransitLine(String number, TransportMode mode, String name) {
        this.number = number;
        this.mode = mode;
        this.name = name;
    }

    public LineStop addStop(Stop stop, int minutesFromStart) {
        RouteRules.checkNextStop(stops, stop, minutesFromStart);
        LineStop lineStop = new LineStop(this, stop, stops.size(), minutesFromStart);
        stops.add(lineStop);
        return lineStop;
    }

    public Trip addTrip(LocalTime departure, DayType dayType) {
        RouteRules.checkNewTrip(stops, trips, departure, dayType);
        Trip trip = new Trip(this, departure, dayType);
        trips.add(RouteRules.insertionIndex(trips, departure), trip);
        return trip;
    }

    public void update(TransportMode mode, String name) {
        this.mode = mode;
        this.name = name;
    }

    public void removeLastStop() {
        if (stops.isEmpty()) {
            throw new NetworkException(NetworkError.NO_STOPS);
        }
        if (!trips.isEmpty() && stops.size() <= RouteRules.MIN_STOPS_FOR_TRIPS) {
            throw new NetworkException(NetworkError.LINE_NEEDS_TWO_STOPS);
        }
        stops.remove(stops.size() - 1);
    }

    public void removeTrip(Long tripId) {
        boolean removed = trips.removeIf(trip -> tripId.equals(trip.getId()));
        if (!removed) {
            throw new NetworkException(NetworkError.NOT_FOUND);
        }
    }

    public Long getId() {
        return id;
    }

    public String getNumber() {
        return number;
    }

    public TransportMode getMode() {
        return mode;
    }

    public String getName() {
        return name;
    }

    public List<LineStop> getStops() {
        return Collections.unmodifiableList(stops);
    }

    public List<Trip> getTrips() {
        return Collections.unmodifiableList(trips);
    }
}
