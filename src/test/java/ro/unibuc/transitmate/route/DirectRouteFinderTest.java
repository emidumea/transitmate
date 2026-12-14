package ro.unibuc.transitmate.route;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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

    @Test
    void ignoresALineThatGoesTheOtherWay() {
        List<RouteOption> options = finder.find(List.of(metro(LocalTime.of(8, 0))), VICTORIEI, UNIRII, LocalTime.of(7, 50));

        assertThat(options).isEmpty();
    }

    @Test
    void takesTheFirstTripThatHasNotLeftTheStopYet() {
        LineSchedule line = metro(LocalTime.of(8, 0), LocalTime.of(8, 8), LocalTime.of(8, 16));

        List<RouteOption> options = finder.find(List.of(line), UNIVERSITATE, VICTORIEI, LocalTime.of(8, 5));

        assertThat(options).containsExactly(
                new RouteOption("M2", "Metrou", LocalTime.of(8, 10), LocalTime.of(8, 14), 4));
    }

    @Test
    void returnsNothingWhenEveryTripHasLeft() {
        List<RouteOption> options = finder.find(List.of(metro(LocalTime.of(8, 0))), UNIRII, VICTORIEI, LocalTime.of(23, 0));

        assertThat(options).isEmpty();
    }

    @Test
    void returnsNothingWhenNoLineServesBothStops() {
        LineSchedule tram = new LineSchedule("T5", "Tramvai", List.of(10L, 11L, UNIVERSITATE), List.of(0, 7, 15),
                List.of(LocalTime.of(8, 0)));

        List<RouteOption> options = finder.find(List.of(tram), UNIRII, VICTORIEI, LocalTime.of(7, 0));

        assertThat(options).isEmpty();
    }

    @Test
    void sortsTheOptionsByArrivalTime() {
        LineSchedule bus = new LineSchedule("101", "Autobuz", List.of(UNIRII, UNIVERSITATE, ROMANA, VICTORIEI),
                List.of(0, 5, 11, 16), List.of(LocalTime.of(8, 0)));

        List<RouteOption> options = finder.find(List.of(bus, metro(LocalTime.of(8, 0))), UNIRII, VICTORIEI,
                LocalTime.of(7, 50));

        assertThat(options).extracting(RouteOption::lineNumber).containsExactly("M2", "101");
    }

    @Test
    void returnsAtMostThreeOptions() {
        List<LineSchedule> lines = List.of(
                lineNumbered("L1", 10), lineNumbered("L2", 12), lineNumbered("L3", 14), lineNumbered("L4", 16));

        List<RouteOption> options = finder.find(lines, UNIRII, VICTORIEI, LocalTime.of(7, 0));

        assertThat(options).extracting(RouteOption::lineNumber).containsExactly("L1", "L2", "L3");
    }

    @Test
    void rejectsASearchFromAStopToItself() {
        assertThatThrownBy(() -> finder.find(List.of(metro(LocalTime.of(8, 0))), UNIRII, UNIRII, LocalTime.of(7, 0)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static LineSchedule lineNumbered(String number, int minutesToVictoriei) {
        return new LineSchedule(number, "Autobuz", List.of(UNIRII, VICTORIEI), List.of(0, minutesToVictoriei),
                List.of(LocalTime.of(8, 0)));
    }
}
