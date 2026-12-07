package com.unip.api.incident;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@WithUserDetails("officer@demo.com")
class IncidentQueryTest {

    @Autowired MockMvc mvc;

    @Test
    void filterByStatusFollowsTheIncident() throws Exception {
        long id = registerIncident();

        mvc.perform(get("/incidents").param("status", "OPEN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == %d)]", id).isNotEmpty());

        mvc.perform(post("/incidents/{id}/analyze", id)).andExpect(status().isOk());

        mvc.perform(get("/incidents").param("status", "OPEN"))
                .andExpect(jsonPath("$[?(@.id == %d)]", id).isEmpty());
        mvc.perform(get("/incidents").param("status", "UNDER_ANALYSIS"))
                .andExpect(jsonPath("$[?(@.id == %d)]", id).isNotEmpty());
    }

    @Test
    void invalidStatusIsBadRequest() throws Exception {
        mvc.perform(get("/incidents").param("status", "FOO")).andExpect(status().isBadRequest());
    }

    @Test
    void historyListsTransitionsInOrder() throws Exception {
        long id = registerIncident();
        mvc.perform(post("/incidents/{id}/analyze", id)).andExpect(status().isOk());

        mvc.perform(get("/incidents/{id}/history", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].previousStatus").value("OPEN"))
                .andExpect(jsonPath("$[0].newStatus").value("UNDER_ANALYSIS"));
    }

    @Test
    void historyOfUnknownIncidentIsNotFound() throws Exception {
        mvc.perform(get("/incidents/{id}/history", 999999)).andExpect(status().isNotFound());
        mvc.perform(get("/incidents/{id}/checks", 999999)).andExpect(status().isNotFound());
    }

    private long registerIncident() throws Exception {
        String json = """
            {"title":"Test incident","description":"Test",
             "type":"WASTE","severity":"LOW","sectorId":1,
             "occurredOn":"2026-10-28"}""";

        String body = mvc.perform(post("/incidents")
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }
}