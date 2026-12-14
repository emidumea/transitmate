package ro.unibuc.transitmate.route;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
class RouteSearchTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void visitorOpensTheSearchPageWithStopSuggestions() throws Exception {
        mockMvc.perform(get("/route"))
                .andExpect(status().isOk())
                .andExpect(view().name("route"))
                .andExpect(model().attribute("stopNames", hasItem("Piata Unirii")))
                .andExpect(model().attributeDoesNotExist("result"));
    }

    @Test
    void findsTheDirectLinesFastestFirst() throws Exception {
        RouteSearchResult result = search("Piata Unirii", "Piata Victoriei", "06:00");

        assertThat(result.options()).extracting(RouteOption::lineNumber).containsExactly("M2", "101");
    }

    @Test
    void stopNamesAreNotCaseSensitive() throws Exception {
        RouteSearchResult result = search("piata unirii", "PIATA VICTORIEI", "06:00");

        assertThat(result.options()).isNotEmpty();
    }

    @Test
    void respectsTheDirectionOfTheLines() throws Exception {
        RouteSearchResult result = search("Piata Victoriei", "Piata Unirii", "06:00");

        assertThat(result.options()).isEmpty();
    }

    @Test
    void unknownStopShowsAnError() throws Exception {
        mockMvc.perform(get("/route").param("from", "Nicaieri").param("to", "Piata Unirii"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("error", "Nu exista statia \"Nicaieri\"."));
    }

    @Test
    void sameStopShowsAnError() throws Exception {
        mockMvc.perform(get("/route").param("from", "Universitate").param("to", "universitate"))
                .andExpect(model().attribute("error", "Alege doua statii diferite."));
    }

    @Test
    void answersInUnderThreeSeconds() throws Exception {
        long start = System.nanoTime();

        search("Politehnica", "Piata Unirii", "07:00");

        long millis = (System.nanoTime() - start) / 1_000_000;
        assertThat(millis).isLessThan(3000);
    }

    private RouteSearchResult search(String from, String to, String time) throws Exception {
        MvcResult result = mockMvc.perform(get("/route").param("from", from).param("to", to).param("time", time))
                .andExpect(status().isOk())
                .andExpect(view().name("route"))
                .andReturn();
        return (RouteSearchResult) result.getModelAndView().getModel().get("result");
    }
}
