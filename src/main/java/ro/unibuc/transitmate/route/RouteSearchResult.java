package ro.unibuc.transitmate.route;

import java.util.List;

public record RouteSearchResult(String fromName, String toName, String afterLabel, String dayTypeLabel,
                                List<RouteOption> options) {
}
