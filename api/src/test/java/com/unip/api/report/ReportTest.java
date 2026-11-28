package com.unip.api.report;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@WithUserDetails("officer@demo.com")
class ReportTest {

    @Autowired MockMvc mvc;

    @Test
    void summaryCountsNewIncident() throws Exception {
        long before = total();
        registerIncident();
        assertEquals(before + 1, total());

        mvc.perform(get("/reports/summary"))
                .andExpect(jsonPath("$.byStatus.OPEN").exists())
                .andExpect(jsonPath("$.byStatus.CLOSED").exists())
                .andExpect(jsonPath("$.byType.LEAK").exists());
    }

    private long total() throws Exception {
        String body = mvc.perform(get("/reports/summary"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.total")).longValue();
    }

    private long registerIncident() throws Exception {
        String json = """
            {"title":"Dripping tap","description":"Drips all day",
             "type":"LEAK","severity":"LOW","sectorId":1,
             "occurredOn":"2026-10-28"}""";

        String body = mvc.perform(post("/incidents")
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }
}