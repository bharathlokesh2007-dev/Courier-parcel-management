package com.example.courier;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.example.courier.Repository.ParcelRepository;

@SpringBootTest
class CourierApplicationTests {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ParcelRepository repository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        repository.deleteAll();
    }

    @Test
    void contextLoads() {
    }

    @Test
    void fullParcelCrudWorkflow() throws Exception {
        String createPayload = """
                {
                  "parcelNumber": "CP100045",
                  "senderName": "Arjun Mehta",
                  "receiverName": "Priya Rao",
                  "parcelWeight": 2.5,
                  "parcelType": "Express",
                  "deliveryAddress": "42 MG Road, Bengaluru",
                  "deliveryStatus": "Booked",
                  "bookingDate": "2026-12-05"
                }
                """;

        // POST /api/parcels
        MvcResult createdResult = mockMvc.perform(post("/api/parcels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.parcelId").isNumber())
                .andExpect(jsonPath("$.parcelNumber", is("CP100045")))
                .andExpect(jsonPath("$.senderName", is("Arjun Mehta")))
                .andExpect(jsonPath("$.receiverName", is("Priya Rao")))
                .andExpect(jsonPath("$.parcelWeight", is(2.5)))
                .andExpect(jsonPath("$.parcelType", is("Express")))
                .andExpect(jsonPath("$.deliveryAddress", is("42 MG Road, Bengaluru")))
                .andExpect(jsonPath("$.deliveryStatus", is("Booked")))
                .andExpect(jsonPath("$.bookingDate", is("2026-12-05")))
                .andReturn();

        // Duplicate parcelNumber -> 409 Conflict
        mockMvc.perform(post("/api/parcels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isConflict());

        String body = createdResult.getResponse().getContentAsString();
        String idStr = body.replaceAll(".*\"parcelId\":(\\d+).*", "$1");

        // GET /api/parcels
        mockMvc.perform(get("/api/parcels"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].parcelNumber", is("CP100045")));

        // GET /api/parcels/{id}
        mockMvc.perform(get("/api/parcels/" + idStr))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.senderName", is("Arjun Mehta")));

        // GET /api/parcels/number/{parcelNumber} & /status/{deliveryStatus}
        mockMvc.perform(get("/api/parcels/number/cp100045"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/parcels/status/booked"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // PUT /api/parcels/{id}
        String updatePayload = """
                {
                  "parcelNumber": "CP100045",
                  "senderName": "Arjun Mehta",
                  "receiverName": "Priya Rao",
                  "parcelWeight": 3.0,
                  "parcelType": "Express",
                  "deliveryAddress": "42 MG Road, Bengaluru",
                  "deliveryStatus": "Delivered",
                  "bookingDate": "2026-12-05"
                }
                """;

        mockMvc.perform(put("/api/parcels/" + idStr)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.parcelWeight", is(3.0)))
                .andExpect(jsonPath("$.deliveryStatus", is("Delivered")));

        // DELETE /api/parcels/{id}
        mockMvc.perform(delete("/api/parcels/" + idStr))
                .andExpect(status().isOk());

        // GET missing -> 404
        mockMvc.perform(get("/api/parcels/" + idStr))
                .andExpect(status().isNotFound());
    }

    @Test
    void validationRejectsBlankParcelNumber() throws Exception {
        String invalidPayload = """
                {
                  "parcelNumber": "",
                  "senderName": "Arjun Mehta",
                  "receiverName": "Priya Rao",
                  "parcelWeight": 1.2,
                  "parcelType": "Standard",
                  "deliveryAddress": "Chennai",
                  "deliveryStatus": "Booked",
                  "bookingDate": "2026-12-05"
                }
                """;

        mockMvc.perform(post("/api/parcels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest());
    }
}
