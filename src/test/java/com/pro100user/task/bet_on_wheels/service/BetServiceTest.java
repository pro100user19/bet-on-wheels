package com.pro100user.task.bet_on_wheels.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BetServiceTest {

    private BetService betService;

    @BeforeEach
    void setUp() {
        betService = new BetService();
    }

    @Test
    void shouldInitializeWithZeroBets() {
        Map<String, Integer> all = betService.getBets(null);

        assertEquals(0, all.get("Ferrari"));
        assertEquals(0, all.get("BMW"));
        assertEquals(0, all.get("Audi"));
        assertEquals(0, all.get("Honda"));
        assertTrue(all.entrySet().stream().allMatch(entry -> entry.getValue() == 0));
    }

    @Test
    void shouldPlaceBet() {
        betService.placeBet("Ferrari", 50);

        Map<String, Integer> ferrari = betService.getBets("Ferrari");
        assertEquals(50, ferrari.get("Ferrari"));
    }

    @Test
    void shouldAccumulateMultipleBets() {
        betService.placeBet("BMW", 10);
        betService.placeBet("BMW", 20);

        Map<String, Integer> bmw = betService.getBets("BMW");
        assertEquals(30, bmw.get("BMW"));
    }

    @Test
    void shouldIgnoreBetOnUnknownCar() {
        betService.placeBet("Tesla", 100);

        Map<String, Integer> tesla = betService.getBets("Tesla");
        assertTrue(tesla.containsKey("error"));
        assertEquals(0, tesla.get("error"));
    }

    @Test
    void shouldReturnAllBetsWhenCarIsNull() {
        betService.placeBet("Audi", 40);

        Map<String, Integer> all = betService.getBets(null);
        assertEquals(40, all.get("Audi"));
        assertEquals(0, all.get("Ferrari"));
    }

    @Test
    void shouldReturnAllBetsWhenCarIsEmpty() {
        betService.placeBet("Honda", 70);

        Map<String, Integer> all = betService.getBets("");
        assertEquals(70, all.get("Honda"));
        assertEquals(0, all.get("BMW"));
    }

    @Test
    void shouldReturnErrorForUnknownCar() {
        Map<String, Integer> result = betService.getBets("Lada");
        assertEquals(1, result.size());
        assertTrue(result.containsKey("error"));
        assertEquals(0, result.get("error"));
    }

    @Test
    void shouldIgnoreZeroBetGracefully() {
        betService.placeBet("Ferrari", 0);
        assertEquals(0, betService.getBets("Ferrari").get("Ferrari"));
    }

    @Test
    void shouldIgnoreNegativeBet() {
        betService.placeBet("Ferrari", -20);
        assertEquals(0, betService.getBets("Ferrari").get("Ferrari"));
    }

    @Test
    void shouldBeThreadSafeWhenPlacingBets() throws InterruptedException {
        int threads = 50;
        int incrementsPerThread = 100;
        try (var executor = Executors.newFixedThreadPool(threads)) {
            var latch = new CountDownLatch(threads);

            for (int i = 0; i < threads; i++) {
                executor.submit(() -> {
                    for (int j = 0; j < incrementsPerThread; j++) {
                        betService.placeBet("Ferrari", 1);
                    }
                    latch.countDown();
                });
            }

            latch.await();
        }

        Map<String, Integer> ferrari = betService.getBets("Ferrari");
        assertEquals(threads * incrementsPerThread, ferrari.get("Ferrari"));
    }
}
