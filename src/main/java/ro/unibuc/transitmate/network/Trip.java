package ro.unibuc.transitmate.network;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalTime;

/**
 * O cursa a liniei: ora de plecare de la capatul liniei, pentru un tip de zi.
 */
@Entity
@Table(name = "trips")
public class Trip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "line_id")
    private TransitLine line;

    @Column(name = "departure_time", nullable = false)
    private LocalTime departureTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "day_type", nullable = false, length = 10)
    private DayType dayType;

    protected Trip() {
        // cerut de JPA
    }

    Trip(TransitLine line, LocalTime departureTime, DayType dayType) {
        this.line = line;
        this.departureTime = departureTime;
        this.dayType = dayType;
    }

    public Long getId() {
        return id;
    }

    public TransitLine getLine() {
        return line;
    }

    public LocalTime getDepartureTime() {
        return departureTime;
    }

    public DayType getDayType() {
        return dayType;
    }
}
