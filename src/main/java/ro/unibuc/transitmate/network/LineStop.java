package ro.unibuc.transitmate.network;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * O statie de pe traseul unei linii, cu pozitia ei si cate minute sunt de la capatul liniei.
 */
@Entity
@Table(name = "line_stops")
public class LineStop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "line_id")
    private TransitLine line;

    @ManyToOne(optional = false)
    @JoinColumn(name = "stop_id")
    private Stop stop;

    @Column(name = "stop_index", nullable = false)
    private int stopIndex;

    @Column(name = "minutes_from_start", nullable = false)
    private int minutesFromStart;

    protected LineStop() {
        // cerut de JPA
    }

    LineStop(TransitLine line, Stop stop, int stopIndex, int minutesFromStart) {
        this.line = line;
        this.stop = stop;
        this.stopIndex = stopIndex;
        this.minutesFromStart = minutesFromStart;
    }

    public Long getId() {
        return id;
    }

    public TransitLine getLine() {
        return line;
    }

    public Stop getStop() {
        return stop;
    }

    public int getStopIndex() {
        return stopIndex;
    }

    public int getMinutesFromStart() {
        return minutesFromStart;
    }
}
