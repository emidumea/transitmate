package ro.unibuc.transitmate.timetable;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DepartureCalculatorTest {

    private static ScheduledService metroAtMinute(int minutes, LocalTime... departures) {
        return new ScheduledService("M2", "Metrou", "Piata Victoriei", minutes, List.of(departures));
    }

    @Test
    void addsTheMinutesToTheStopToEachTripDeparture() {
        List<Departure> next = DepartureCalculator.nextDepartures(
                List.of(metroAtMinute(4, LocalTime.of(7, 0), LocalTime.of(7, 15))), LocalTime.of(6, 0), 10);

        assertThat(next).extracting(Departure::time).containsExactly(LocalTime.of(7, 4), LocalTime.of(7, 19));
    }

    @Test
    void skipsDeparturesThatAlreadyLeft() {
        List<Departure> next = DepartureCalculator.nextDepartures(
                List.of(metroAtMinute(4, LocalTime.of(7, 0), LocalTime.of(7, 15))), LocalTime.of(7, 10), 10);

        assertThat(next).extracting(Departure::time).containsExactly(LocalTime.of(7, 19));
    }

    @Test
    void keepsADepartureThatLeavesRightNow() {
        List<Departure> next = DepartureCalculator.nextDepartures(
                List.of(metroAtMinute(4, LocalTime.of(7, 0))), LocalTime.of(7, 4), 10);

        assertThat(next).hasSize(1);
    }

    @Test
    void mergesSeveralLinesSortedByTime() {
        ScheduledService bus = new ScheduledService("101", "Autobuz", "Gara de Nord", 5, List.of(LocalTime.of(7, 0)));
        ScheduledService metro = metroAtMinute(2, LocalTime.of(7, 1), LocalTime.of(7, 9));

        List<Departure> next = DepartureCalculator.nextDepartures(List.of(bus, metro), LocalTime.of(6, 0), 10);

        assertThat(next).extracting(Departure::lineNumber).containsExactly("M2", "101", "M2");
        assertThat(next).extracting(Departure::timeLabel).containsExactly("07:03", "07:05", "07:11");
    }

    @Test
    void returnsAtMostTheRequestedNumberOfDepartures() {
        List<LocalTime> trips = new ArrayList<>();
        for (int i = 0; i < 15; i++) {
            trips.add(LocalTime.of(7, 0).plusMinutes(10L * i));
        }
        ScheduledService service = new ScheduledService("M2", "Metrou", "Piata Victoriei", 0, trips);

        List<Departure> next = DepartureCalculator.nextDepartures(List.of(service), LocalTime.of(6, 0), 10);

        assertThat(next).hasSize(10);
        assertThat(next.get(0).time()).isEqualTo(LocalTime.of(7, 0));
    }

    @Test
    void ignoresTripsThatReachTheStopAfterMidnight() {
        List<Departure> next = DepartureCalculator.nextDepartures(
                List.of(metroAtMinute(10, LocalTime.of(23, 55))), LocalTime.of(0, 0), 10);

        assertThat(next).isEmpty();
    }
}
