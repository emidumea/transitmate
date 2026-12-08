package ro.unibuc.transitmate.timetable;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import ro.unibuc.transitmate.network.StopRepository;
import ro.unibuc.transitmate.network.TransitLineRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
class StopTimetableTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StopRepository stopRepository;

    @Autowired
    private TransitLineRepository lineRepository;

    @Test
    void visitorSeesTheListOfStops() throws Exception {
        mockMvc.perform(get("/stops"))
                .andExpect(status().isOk())
                .andExpect(view().name("stops"))
                .andExpect(content().string(containsString("Piata Unirii")));
    }

    @Test
    void timetableShowsEveryLineThatStopsThere() throws Exception {
        Long universitate = stopRepository.findByNameIgnoreCase("Universitate").orElseThrow().getId();

        StopTimetable timetable = timetable("/stops/" + universitate);

        assertThat(timetable.stopName()).isEqualTo("Universitate");
        assertThat(timetable.lines()).extracting(StopTimetable.LineOption::label)
                .containsExactly("101 (Autobuz)", "M2 (Metrou)", "T5 (Tramvai)");
        assertThat(timetable.departures()).hasSizeLessThanOrEqualTo(10);
    }

    @Test
    void filterKeepsOnlyTheChosenLine() throws Exception {
        Long universitate = stopRepository.findByNameIgnoreCase("Universitate").orElseThrow().getId();
        Long metro = lineRepository.findByNumberIgnoreCase("M2").orElseThrow().getId();

        StopTimetable timetable = timetable("/stops/" + universitate + "?line=" + metro);

        assertThat(timetable.selectedLine()).isEqualTo(metro);
        assertThat(timetable.departures()).allSatisfy(departure -> assertThat(departure.lineNumber()).isEqualTo("M2"));
    }

    @Test
    void terminusHasNoDeparturesForTheLineThatEndsThere() throws Exception {
        Long garaDeNord = stopRepository.findByNameIgnoreCase("Gara de Nord").orElseThrow().getId();

        StopTimetable timetable = timetable("/stops/" + garaDeNord);

        assertThat(timetable.departures()).isEmpty();
    }

    @Test
    void unknownStopGoesBackToTheList() throws Exception {
        mockMvc.perform(get("/stops/999999"))
                .andExpect(redirectedUrl("/stops"));
    }

    private StopTimetable timetable(String url) throws Exception {
        MvcResult result = mockMvc.perform(get(url))
                .andExpect(status().isOk())
                .andExpect(view().name("stop-timetable"))
                .andReturn();
        return (StopTimetable) result.getModelAndView().getModel().get("timetable");
    }
}
