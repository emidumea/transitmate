package ro.unibuc.transitmate.route;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalTime;

@Controller
public class RouteController {

    private final RouteSearchService routeSearchService;

    public RouteController(RouteSearchService routeSearchService) {
        this.routeSearchService = routeSearchService;
    }

    @GetMapping("/route")
    public String route(@RequestParam(required = false) String from,
                        @RequestParam(required = false) String to,
                        @RequestParam(required = false) @DateTimeFormat(pattern = "HH:mm") LocalTime time,
                        Model model) {
        model.addAttribute("stopNames", routeSearchService.stopNames());
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        model.addAttribute("time", time == null ? "" : time.toString());
        boolean searched = from != null && to != null && !from.isBlank() && !to.isBlank();
        if (searched) {
            try {
                model.addAttribute("result", routeSearchService.search(from, to, time));
            } catch (RouteSearchException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        return "route";
    }
}
