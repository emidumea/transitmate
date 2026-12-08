package ro.unibuc.transitmate.network;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reteaua de transport initiala (date simulate). Adminul o poate modifica din /admin/network.
 */
@Component
public class NetworkSeeder implements CommandLineRunner {

    private final StopRepository stopRepository;
    private final TransitLineRepository lineRepository;

    public NetworkSeeder(StopRepository stopRepository, TransitLineRepository lineRepository) {
        this.stopRepository = stopRepository;
        this.lineRepository = lineRepository;
    }

    @Override
    public void run(String... args) {
        if (lineRepository.count() > 0) {
            return;
        }
        Map<String, Stop> stops = new LinkedHashMap<>();
        for (String name : List.of("Politehnica", "Eroilor", "Universitate", "Piata Unirii",
                "Piata Romana", "Piata Victoriei", "Gara de Nord")) {
            stops.put(name, stopRepository.save(new Stop(name)));
        }

        TransitLine metro = new TransitLine("M2", TransportMode.METRO, "Piata Unirii - Piata Victoriei");
        metro.addStop(stops.get("Piata Unirii"), 0);
        metro.addStop(stops.get("Universitate"), 2);
        metro.addStop(stops.get("Piata Romana"), 4);
        metro.addStop(stops.get("Piata Victoriei"), 6);
        addTrips(metro, DayType.WEEKDAY, LocalTime.of(5, 30), LocalTime.of(23, 0), 8);
        addTrips(metro, DayType.WEEKEND, LocalTime.of(6, 0), LocalTime.of(23, 0), 12);
        lineRepository.save(metro);

        TransitLine bus = new TransitLine("101", TransportMode.BUS, "Piata Unirii - Gara de Nord");
        bus.addStop(stops.get("Piata Unirii"), 0);
        bus.addStop(stops.get("Universitate"), 5);
        bus.addStop(stops.get("Piata Romana"), 11);
        bus.addStop(stops.get("Piata Victoriei"), 16);
        bus.addStop(stops.get("Gara de Nord"), 24);
        addTrips(bus, DayType.WEEKDAY, LocalTime.of(6, 0), LocalTime.of(22, 30), 15);
        addTrips(bus, DayType.WEEKEND, LocalTime.of(7, 0), LocalTime.of(22, 0), 20);
        lineRepository.save(bus);

        TransitLine tram = new TransitLine("T5", TransportMode.TRAM, "Politehnica - Piata Unirii");
        tram.addStop(stops.get("Politehnica"), 0);
        tram.addStop(stops.get("Eroilor"), 7);
        tram.addStop(stops.get("Universitate"), 15);
        tram.addStop(stops.get("Piata Unirii"), 20);
        addTrips(tram, DayType.WEEKDAY, LocalTime.of(5, 45), LocalTime.of(22, 45), 12);
        addTrips(tram, DayType.WEEKEND, LocalTime.of(6, 30), LocalTime.of(22, 30), 20);
        lineRepository.save(tram);
    }

    private static void addTrips(TransitLine line, DayType dayType, LocalTime first, LocalTime last, int everyMinutes) {
        for (LocalTime time = first; !time.isAfter(last); time = time.plusMinutes(everyMinutes)) {
            line.addTrip(time, dayType);
        }
    }
}
