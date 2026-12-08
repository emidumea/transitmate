package ro.unibuc.transitmate.network;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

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
}
