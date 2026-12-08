package ro.unibuc.transitmate.network;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "stops")
public class Stop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String name;

    protected Stop() {
        // cerut de JPA
    }

    public Stop(String name) {
        this.name = name;
    }

    public void rename(String name) {
        this.name = name;
    }

    boolean isSameAs(Stop other) {
        return this == other || (id != null && id.equals(other.id));
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
