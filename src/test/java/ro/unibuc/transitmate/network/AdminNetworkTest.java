package ro.unibuc.transitmate.network;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import ro.unibuc.transitmate.network.NetworkViews.LineDetail;

import java.time.LocalTime;


import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(username = "admin@transitmate.ro", roles = "ADMIN")
class AdminNetworkTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StopRepository stopRepository;

    @Autowired
    private TransitLineRepository lineRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void adminSeesTheSeededNetwork() throws Exception {
        mockMvc.perform(get("/admin/network"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/network"))
                .andExpect(model().attribute("lines", hasSize(3)))
                .andExpect(model().attribute("stops", hasSize(7)));
    }

    @Test
    void adminDashboardLinksToTheNetwork() throws Exception {
        mockMvc.perform(get("/admin"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("adminTools", true));
    }

    @Test
    void createsAStop() throws Exception {
        mockMvc.perform(post("/admin/network/stops").with(csrf()).param("name", "  Lizeanu "))
                .andExpect(redirectedUrl("/admin/network"));

        assertThat(stopRepository.existsByNameIgnoreCase("Lizeanu")).isTrue();
    }

    @Test
    void rejectsADuplicateStopName() throws Exception {
        mockMvc.perform(post("/admin/network/stops").with(csrf()).param("name", "piata unirii"))
                .andExpect(flash().attribute("error", NetworkError.DUPLICATE_STOP.getMessage()));
    }

    @Test
    void rejectsABlankName() throws Exception {
        mockMvc.perform(post("/admin/network/stops").with(csrf()).param("name", "   "))
                .andExpect(flash().attribute("error", NetworkError.BLANK_NAME.getMessage()));
    }

    @Test
    void renamesAStop() throws Exception {
        Long stopId = stopRepository.save(new Stop("Obor")).getId();

        mockMvc.perform(post("/admin/network/stops/{id}/rename", stopId).with(csrf()).param("name", "Piata Obor"))
                .andExpect(redirectedUrl("/admin/network"));

        assertThat(stopRepository.findById(stopId).orElseThrow().getName()).isEqualTo("Piata Obor");
    }

    @Test
    void deletesAnUnusedStop() throws Exception {
        Long stopId = stopRepository.save(new Stop("Obor")).getId();

        mockMvc.perform(post("/admin/network/stops/{id}/delete", stopId).with(csrf()))
                .andExpect(redirectedUrl("/admin/network"));

        assertThat(stopRepository.existsById(stopId)).isFalse();
    }

    @Test
    void cannotDeleteAStopUsedOnALine() throws Exception {
        Long stopId = stopRepository.findByNameIgnoreCase("Piata Unirii").orElseThrow().getId();

        mockMvc.perform(post("/admin/network/stops/{id}/delete", stopId).with(csrf()))
                .andExpect(flash().attribute("error", NetworkError.STOP_IN_USE.getMessage()));

        assertThat(stopRepository.existsById(stopId)).isTrue();
    }

    @Test
    void buildsALineWithStopsAndTrips() throws Exception {
        Long firstStop = stopRepository.save(new Stop("Obor")).getId();
        Long secondStop = stopRepository.save(new Stop("Iancului")).getId();

        mockMvc.perform(post("/admin/network/lines").with(csrf())
                        .param("number", "200").param("mode", "BUS").param("name", "Obor - Iancului"))
                .andExpect(status().is3xxRedirection());
        Long lineId = lineRepository.findByNumberIgnoreCase("200").orElseThrow().getId();

        addStop(lineId, firstStop, 0);
        addStop(lineId, secondStop, 6);
        mockMvc.perform(post("/admin/network/lines/{id}/trips", lineId).with(csrf())
                        .param("departure", "07:30").param("dayType", "WEEKDAY"))
                .andExpect(redirectedUrl("/admin/network/lines/" + lineId))
                .andExpect(flash().attributeExists("message"));
        entityManager.flush();

        LineDetail line = lineDetail(lineId);
        assertThat(line.stops()).extracting(NetworkViews.LineStopView::stopName).containsExactly("Obor", "Iancului");
        assertThat(line.trips()).extracting(NetworkViews.TripView::departure).containsExactly("07:30");
    }

    @Test
    void rejectsAStopTimeThatIsNotAfterThePreviousStop() throws Exception {
        Long firstStop = stopRepository.save(new Stop("Obor")).getId();
        Long secondStop = stopRepository.save(new Stop("Iancului")).getId();
        Long lineId = lineRepository.save(new TransitLine("200", TransportMode.BUS, "Obor - Iancului")).getId();
        addStop(lineId, firstStop, 0);

        mockMvc.perform(post("/admin/network/lines/{id}/stops", lineId).with(csrf())
                        .param("stopId", secondStop.toString()).param("minutesFromStart", "0"))
                .andExpect(flash().attribute("error", NetworkError.TIME_NOT_INCREASING.getMessage()));
    }

    @Test
    void rejectsADuplicateLineNumber() throws Exception {
        mockMvc.perform(post("/admin/network/lines").with(csrf())
                        .param("number", "m2").param("mode", "METRO").param("name", "Alt traseu"))
                .andExpect(redirectedUrl("/admin/network"))
                .andExpect(flash().attribute("error", NetworkError.DUPLICATE_LINE.getMessage()));
    }

    @Test
    void updatesALine() throws Exception {
        Long lineId = lineRepository.findByNumberIgnoreCase("101").orElseThrow().getId();

        mockMvc.perform(post("/admin/network/lines/{id}/update", lineId).with(csrf())
                        .param("mode", "TRAM").param("name", "Traseu nou"))
                .andExpect(redirectedUrl("/admin/network/lines/" + lineId));

        LineDetail line = lineDetail(lineId);
        assertThat(line.mode()).isEqualTo(TransportMode.TRAM);
        assertThat(line.name()).isEqualTo("Traseu nou");
    }

    @Test
    void deletesATripAndTheLastStop() throws Exception {
        TransitLine line = new TransitLine("200", TransportMode.BUS, "Obor - Iancului");
        line.addStop(stopRepository.save(new Stop("Obor")), 0);
        line.addStop(stopRepository.save(new Stop("Iancului")), 6);
        line.addStop(stopRepository.save(new Stop("Muncii")), 10);
        line.addTrip(LocalTime.of(7, 30), DayType.WEEKDAY);
        Long lineId = lineRepository.saveAndFlush(line).getId();
        Long tripId = line.getTrips().get(0).getId();

        mockMvc.perform(post("/admin/network/lines/{id}/trips/{tripId}/delete", lineId, tripId).with(csrf()))
                .andExpect(flash().attributeExists("message"));
        mockMvc.perform(post("/admin/network/lines/{id}/stops/remove-last", lineId).with(csrf()))
                .andExpect(flash().attributeExists("message"));
        entityManager.flush();

        LineDetail detail = lineDetail(lineId);
        assertThat(detail.trips()).isEmpty();
        assertThat(detail.stops()).hasSize(2);
    }

    @Test
    void deletesALine() throws Exception {
        Long lineId = lineRepository.findByNumberIgnoreCase("T5").orElseThrow().getId();

        mockMvc.perform(post("/admin/network/lines/{id}/delete", lineId).with(csrf()))
                .andExpect(redirectedUrl("/admin/network"));

        assertThat(lineRepository.existsById(lineId)).isFalse();
    }

    @Test
    void unknownLineGoesBackToTheNetwork() throws Exception {
        mockMvc.perform(get("/admin/network/lines/{id}", 999999))
                .andExpect(redirectedUrl("/admin/network"));
    }

    @Test
    @WithMockUser(username = "ana.pop@example.com", roles = "RIDER")
    void riderCannotOpenTheNetworkAdministration() throws Exception {
        mockMvc.perform(get("/admin/network"))
                .andExpect(status().isForbidden());
    }

    private void addStop(Long lineId, Long stopId, int minutes) throws Exception {
        mockMvc.perform(post("/admin/network/lines/{id}/stops", lineId).with(csrf())
                        .param("stopId", stopId.toString()).param("minutesFromStart", String.valueOf(minutes)))
                .andExpect(flash().attributeExists("message"));
    }

    private LineDetail lineDetail(Long lineId) throws Exception {
        MvcResult result = mockMvc.perform(get("/admin/network/lines/{id}", lineId))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/line"))
                .andReturn();
        return (LineDetail) result.getModelAndView().getModel().get("line");
    }

}
