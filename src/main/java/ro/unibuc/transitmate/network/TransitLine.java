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
        if (stops.isEmpty() && minutesFromStart != 0) {
            throw new NetworkException(NetworkError.FIRST_STOP_NOT_AT_ZERO);
        }
        if (!stops.isEmpty() && minutesFromStart <= stops.get(stops.size() - 1).getMinutesFromStart()) {
            throw new NetworkException(NetworkError.TIME_NOT_INCREASING);
        }
        if (stops.stream().anyMatch(existing -> existing.getStop().isSameAs(stop))) {
            throw new NetworkException(NetworkError.STOP_ALREADY_ON_LINE);
        }
        LineStop lineStop = new LineStop(this, stop, stops.size(), minutesFromStart);
        stops.add(lineStop);
        return lineStop;
    }

    public Trip addTrip(LocalTime departure, DayType dayType) {
        if (stops.size() < 2) {
            throw new NetworkException(NetworkError.LINE_NEEDS_TWO_STOPS);
        }
        boolean duplicate = trips.stream()
                .anyMatch(trip -> trip.getDayType() == dayType && trip.getDepartureTime().equals(departure));
        if (duplicate) {
            throw new NetworkException(NetworkError.DUPLICATE_TRIP);
        }
        Trip trip = new Trip(this, departure, dayType);
        int index = 0;
        while (index < trips.size() && !trips.get(index).getDepartureTime().isAfter(departure)) {
            index++;
        }
        trips.add(index, trip);
        return trip;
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
