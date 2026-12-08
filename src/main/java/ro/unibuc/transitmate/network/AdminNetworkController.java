package ro.unibuc.transitmate.network;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalTime;

@Controller
@RequestMapping("/admin/network")
public class AdminNetworkController {

    private static final String OVERVIEW = "redirect:/admin/network";

    private final NetworkAdminService networkAdminService;

    public AdminNetworkController(NetworkAdminService networkAdminService) {
        this.networkAdminService = networkAdminService;
    }

    @GetMapping
    public String overview(Model model) {
        model.addAttribute("stops", networkAdminService.stops());
        model.addAttribute("lines", networkAdminService.lines());
        model.addAttribute("modes", TransportMode.values());
        return "admin/network";
    }

    @GetMapping("/lines/{lineId}")
    public String line(@PathVariable Long lineId, Model model) {
        model.addAttribute("line", networkAdminService.line(lineId));
        model.addAttribute("stops", networkAdminService.stops());
        model.addAttribute("modes", TransportMode.values());
        model.addAttribute("dayTypes", DayType.values());
        return "admin/line";
    }

    @PostMapping("/stops")
    public String createStop(@RequestParam String name, RedirectAttributes redirect) {
        return run(redirect, OVERVIEW, () -> networkAdminService.createStop(name));
    }

    @PostMapping("/stops/{stopId}/rename")
    public String renameStop(@PathVariable Long stopId, @RequestParam String name, RedirectAttributes redirect) {
        return run(redirect, OVERVIEW, () -> networkAdminService.renameStop(stopId, name));
    }

    @PostMapping("/stops/{stopId}/delete")
    public String deleteStop(@PathVariable Long stopId, RedirectAttributes redirect) {
        return run(redirect, OVERVIEW, () -> networkAdminService.deleteStop(stopId));
    }

    @PostMapping("/lines")
    public String createLine(@RequestParam String number,
                             @RequestParam TransportMode mode,
                             @RequestParam String name,
                             RedirectAttributes redirect) {
        try {
            Long lineId = networkAdminService.createLine(number, mode, name);
            return lineView(lineId);
        } catch (NetworkException e) {
            redirect.addFlashAttribute("error", e.getError().getMessage());
            return OVERVIEW;
        }
    }

    @PostMapping("/lines/{lineId}/update")
    public String updateLine(@PathVariable Long lineId,
                             @RequestParam TransportMode mode,
                             @RequestParam String name,
                             RedirectAttributes redirect) {
        return run(redirect, lineView(lineId), () -> networkAdminService.updateLine(lineId, mode, name));
    }

    @PostMapping("/lines/{lineId}/delete")
    public String deleteLine(@PathVariable Long lineId, RedirectAttributes redirect) {
        return run(redirect, OVERVIEW, () -> networkAdminService.deleteLine(lineId));
    }

    @PostMapping("/lines/{lineId}/stops")
    public String addStop(@PathVariable Long lineId,
                          @RequestParam Long stopId,
                          @RequestParam int minutesFromStart,
                          RedirectAttributes redirect) {
        return run(redirect, lineView(lineId), () -> networkAdminService.addStopToLine(lineId, stopId, minutesFromStart));
    }

    @PostMapping("/lines/{lineId}/stops/remove-last")
    public String removeLastStop(@PathVariable Long lineId, RedirectAttributes redirect) {
        return run(redirect, lineView(lineId), () -> networkAdminService.removeLastStop(lineId));
    }

    @PostMapping("/lines/{lineId}/trips")
    public String addTrip(@PathVariable Long lineId,
                          @RequestParam @DateTimeFormat(pattern = "HH:mm") LocalTime departure,
                          @RequestParam DayType dayType,
                          RedirectAttributes redirect) {
        return run(redirect, lineView(lineId), () -> networkAdminService.addTrip(lineId, departure, dayType));
    }

    @PostMapping("/lines/{lineId}/trips/{tripId}/delete")
    public String deleteTrip(@PathVariable Long lineId, @PathVariable Long tripId, RedirectAttributes redirect) {
        return run(redirect, lineView(lineId), () -> networkAdminService.deleteTrip(lineId, tripId));
    }

    @ExceptionHandler(NetworkException.class)
    public String missing() {
        return OVERVIEW;
    }

    private static String lineView(Long lineId) {
        return "redirect:/admin/network/lines/" + lineId;
    }

    private static String run(RedirectAttributes redirect, String target, Runnable action) {
        try {
            action.run();
            redirect.addFlashAttribute("message", "Modificarea a fost salvata.");
        } catch (NetworkException e) {
            redirect.addFlashAttribute("error", e.getError().getMessage());
        }
        return target;
    }
}
