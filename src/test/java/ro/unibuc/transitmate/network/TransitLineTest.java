package ro.unibuc.transitmate.network;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;

class TransitLineTest {

    private final Stop unirii = new Stop("Piata Unirii");
    private final Stop universitate = new Stop("Universitate");
    private final Stop romana = new Stop("Piata Romana");

    @Test
    void keepsStopsInRouteOrderWithTheirMinutesFromStart() {
        TransitLine line = new TransitLine("101", TransportMode.BUS, "Piata Unirii - Piata Romana");

        line.addStop(unirii, 0);
        line.addStop(universitate, 4);
        line.addStop(romana, 9);

        assertThat(line.getStops()).extracting(LineStop::getStop).containsExactly(unirii, universitate, romana);
        assertThat(line.getStops()).extracting(LineStop::getMinutesFromStart).containsExactly(0, 4, 9);
        assertThat(line.getStops()).extracting(LineStop::getStopIndex).containsExactly(0, 1, 2);
    }

    @Test
    void firstStopMustBeAtMinuteZero() {
        TransitLine line = newLine();

        NetworkError error = errorFor(() -> line.addStop(unirii, 3));

        assertThat(error).isEqualTo(NetworkError.FIRST_STOP_NOT_AT_ZERO);
        assertThat(line.getStops()).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(ints = {4, 2})
    void rejectsATimeThatIsNotAfterThePreviousStop(int minutes) {
        TransitLine line = newLine();
        line.addStop(unirii, 0);
        line.addStop(universitate, 4);

        NetworkError error = errorFor(() -> line.addStop(romana, minutes));

        assertThat(error).isEqualTo(NetworkError.TIME_NOT_INCREASING);
        assertThat(line.getStops()).hasSize(2);
    }

    @Test
    void rejectsTheSameStopTwiceOnOneLine() {
        TransitLine line = newLine();
        line.addStop(unirii, 0);

        NetworkError error = errorFor(() -> line.addStop(unirii, 5));

        assertThat(error).isEqualTo(NetworkError.STOP_ALREADY_ON_LINE);
    }

    @Test
    void keepsTripsInDepartureOrder() {
        TransitLine line = lineWithTwoStops();

        line.addTrip(LocalTime.of(8, 30), DayType.WEEKDAY);
        line.addTrip(LocalTime.of(7, 0), DayType.WEEKDAY);
        line.addTrip(LocalTime.of(7, 45), DayType.WEEKDAY);

        assertThat(line.getTrips()).extracting(Trip::getDepartureTime)
                .containsExactly(LocalTime.of(7, 0), LocalTime.of(7, 45), LocalTime.of(8, 30));
    }

    @Test
    void rejectsATripOnALineWithFewerThanTwoStops() {
        TransitLine line = newLine();
        line.addStop(unirii, 0);

        NetworkError error = errorFor(() -> line.addTrip(LocalTime.of(7, 0), DayType.WEEKDAY));

        assertThat(error).isEqualTo(NetworkError.LINE_NEEDS_TWO_STOPS);
        assertThat(line.getTrips()).isEmpty();
    }

    @Test
    void rejectsTheSameDepartureTwiceForTheSameDayType() {
        TransitLine line = lineWithTwoStops();
        line.addTrip(LocalTime.of(7, 0), DayType.WEEKDAY);

        NetworkError error = errorFor(() -> line.addTrip(LocalTime.of(7, 0), DayType.WEEKDAY));

        assertThat(error).isEqualTo(NetworkError.DUPLICATE_TRIP);
    }

    @Test
    void allowsTheSameDepartureOnADifferentDayType() {
        TransitLine line = lineWithTwoStops();
        line.addTrip(LocalTime.of(7, 0), DayType.WEEKDAY);

        line.addTrip(LocalTime.of(7, 0), DayType.WEEKEND);

        assertThat(line.getTrips()).hasSize(2);
    }

    private TransitLine lineWithTwoStops() {
        TransitLine line = newLine();
        line.addStop(unirii, 0);
        line.addStop(universitate, 4);
        return line;
    }

    private TransitLine newLine() {
        return new TransitLine("101", TransportMode.BUS, "Piata Unirii - Piata Romana");
    }

    private NetworkError errorFor(Runnable action) {
        try {
            action.run();
        } catch (NetworkException e) {
            return e.getError();
        }
        return fail("Se astepta NetworkException");
    }
}
