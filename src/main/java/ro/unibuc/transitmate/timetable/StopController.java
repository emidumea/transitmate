package ro.unibuc.transitmate.timetable;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import ro.unibuc.transitmate.network.NetworkException;

@Controller
public class StopController {

    private final TimetableService timetableService;

    public StopController(TimetableService timetableService) {
        this.timetableService = timetableService;
    }

    @GetMapping("/stops")
    public String stops(Model model) {
        model.addAttribute("stops", timetableService.stops());
        return "stops";
    }

    @GetMapping("/stops/{stopId}")
    public String timetable(@PathVariable Long stopId,
                            @RequestParam(required = false) Long line,
                            Model model) {
        model.addAttribute("timetable", timetableService.timetable(stopId, line));
        return "stop-timetable";
    }

    @ExceptionHandler(NetworkException.class)
    public String unknownStop() {
        return "redirect:/stops";
    }
}
