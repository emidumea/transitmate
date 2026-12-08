package ro.unibuc.transitmate.network;

import java.time.LocalTime;
import java.util.List;

/**
 * Regulile pentru traseul si cursele unei linii (US-29), intr-un singur loc.
 */
final class RouteRules {

    static final int MIN_STOPS_FOR_TRIPS = 2;

    private RouteRules() {
    }

    static void checkNextStop(List<LineStop> stops, Stop stop, int minutesFromStart) {
        if (stops.isEmpty() && minutesFromStart != 0) {
            throw new NetworkException(NetworkError.FIRST_STOP_NOT_AT_ZERO);
        }
        if (!stops.isEmpty() && minutesFromStart <= lastOf(stops).getMinutesFromStart()) {
            throw new NetworkException(NetworkError.TIME_NOT_INCREASING);
        }
        if (stops.stream().anyMatch(existing -> existing.getStop().isSameAs(stop))) {
            throw new NetworkException(NetworkError.STOP_ALREADY_ON_LINE);
        }
    }

    static void checkNewTrip(List<LineStop> stops, List<Trip> trips, LocalTime departure, DayType dayType) {
        if (stops.size() < MIN_STOPS_FOR_TRIPS) {
            throw new NetworkException(NetworkError.LINE_NEEDS_TWO_STOPS);
        }
        boolean duplicate = trips.stream()
                .anyMatch(trip -> trip.getDayType() == dayType && trip.getDepartureTime().equals(departure));
        if (duplicate) {
            throw new NetworkException(NetworkError.DUPLICATE_TRIP);
        }
    }

    static int insertionIndex(List<Trip> trips, LocalTime departure) {
        int index = 0;
        while (index < trips.size() && !trips.get(index).getDepartureTime().isAfter(departure)) {
            index++;
        }
        return index;
    }

    private static LineStop lastOf(List<LineStop> stops) {
        return stops.get(stops.size() - 1);
    }
}
