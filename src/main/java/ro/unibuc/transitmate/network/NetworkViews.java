package ro.unibuc.transitmate.network;

import java.util.List;

/**
 * Datele afisate in paginile de administrare a retelei, citite in interiorul tranzactiei.
 */
public final class NetworkViews {

    private NetworkViews() {
    }

    public record StopView(Long id, String name) {
    }

    public record LineSummary(Long id, String number, String modeLabel, String name, int stopCount, int tripCount) {
    }

    public record LineStopView(int order, String stopName, int minutesFromStart) {
    }

    public record TripView(Long id, String departure, String dayTypeLabel) {
    }

    public record LineDetail(Long id, String number, TransportMode mode, String name,
                             List<LineStopView> stops, List<TripView> trips) {
    }
}
