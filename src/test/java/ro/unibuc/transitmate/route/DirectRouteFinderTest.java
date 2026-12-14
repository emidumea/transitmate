package ro.unibuc.transitmate.route;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DirectRouteFinderTest {

    private static final long UNIRII = 1;
    private static final long UNIVERSITATE = 2;
    private static final long ROMANA = 3;
    private static final long VICTORIEI = 4;

    private final DirectRouteFinder finder = new DirectRouteFinder();

    private static LineSchedule metro(LocalTime... departures) {
        return new LineSchedule("M2", "Metrou",
                List.of(UNIRII, UNIVERSITATE, ROMANA, VICTORIEI), List.of(0, 2, 4, 6), List.of(departures));
    }

    @Test
    void findsTheDirectLineBetweenTwoStops() {
        List<RouteOption> options = finder.find(List.of(metro(LocalTime.of(8, 0))), UNIRII, VICTORIEI, LocalTime.of(7, 50));

        assertThat(options).containsExactly(
                new RouteOption("M2", "Metrou", LocalTime.of(8, 0), LocalTime.of(8, 6), 6));
    }
}
