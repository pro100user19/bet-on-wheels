package com.pro100user.task.bet_on_wheels.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pro100user.task.bet_on_wheels.model.BetRequest;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.stream.Stream;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class BetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @Order(1)
    void getBets_withoutCar_shouldReturnsAllBets() throws Exception {
        mockMvc.perform(get("/bets")).andExpect(status().isOk()).andExpect(jsonPath("$.Ferrari").value(0)).andExpect(jsonPath("$.BMW").value(0)).andExpect(jsonPath("$.Audi").value(0)).andExpect(jsonPath("$.Honda").value(0));
    }

    @Test
    @Order(2)
    void getBets_withCar_shouldReturnSingleCarBet() throws Exception {
        mockMvc.perform(get("/bets").param("car", "Ferrari")).andExpect(status().isOk()).andExpect(jsonPath("$.Ferrari").value(0));
    }

    @Test
    void getBets_withUnknownCar_shouldReturnsError() throws Exception {
        mockMvc.perform(get("/bets").param("car", "Lada")).andExpect(status().isOk()).andExpect(jsonPath("$.error").value(0));
    }

    @Test
    @Order(3)
    void placeBet_withValidRequest_shouldPlaceBet() throws Exception {
        BetRequest request = new BetRequest("Ferrari", 100);

        mockMvc.perform(post("/bets/place").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request))).andExpect(status().isOk()).andExpect(content().string("Bet placed: 100$ on Ferrari"));

        mockMvc.perform(get("/bets").param("car", "Ferrari")).andExpect(status().isOk()).andExpect(jsonPath("$.Ferrari").value(100));
    }

    @Test
    @Order(4)
    void placeBet_multipleTimes_shouldAccumulateBets() throws Exception {
        BetRequest first = new BetRequest("BMW", 50);
        BetRequest second = new BetRequest("BMW", 70);

        mockMvc.perform(post("/bets/place").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(first))).andExpect(status().isOk()).andExpect(content().string("Bet placed: 50$ on BMW"));

        mockMvc.perform(post("/bets/place").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(second))).andExpect(status().isOk()).andExpect(content().string("Bet placed: 70$ on BMW"));

        mockMvc.perform(get("/bets").param("car", "BMW")).andExpect(status().isOk()).andExpect(jsonPath("$.BMW").value(120));
    }

    @Test
    void placeBet_withUnknownCar_shouldReturnErrorMessage() throws Exception {
        BetRequest request = new BetRequest("unknown", 200);

        mockMvc.perform(post("/bets/place").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request))).andExpect(status().isOk()).andExpect(content().string("Unknown car"));
    }

    static Stream<String> invalidBetRequests() {
        return Stream.of(
                // empty car
                """
                        { "car": "", "amount": 50 }
                        """,
                // missing amount
                """
                        { "car": "Ferrari" }
                        """,
                // missing car
                """
                        { "amount": 100 }
                        """);
    }

    @ParameterizedTest
    @MethodSource("invalidBetRequests")
    void placeBet_withInvalidRequest_shouldReturnBadRequest(String json) throws Exception {
        mockMvc.perform(post("/bets/place").contentType(MediaType.APPLICATION_JSON).content(json)).andExpect(status().isBadRequest());
    }
}