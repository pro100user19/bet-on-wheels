package com.pro100user.task.bet_on_wheels.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import static java.util.stream.Collectors.toMap;

@Service
public class BetService {

    private final Map<String, AtomicInteger> bets = new ConcurrentHashMap<>();

    public BetService() {
        bets.put("Ferrari", new AtomicInteger(0));
        bets.put("BMW", new AtomicInteger(0));
        bets.put("Audi", new AtomicInteger(0));
        bets.put("Honda", new AtomicInteger(0));
    }

    public void placeBet(String car, int amount) {
        if (amount > 0) {
            bets.computeIfPresent(car, (k, v) -> {
                v.addAndGet(amount);
                return v;
            });
        }
    }

    public Map<String, Integer> getBets(String car) {
        if (car == null || car.isEmpty()) {
            return bets.entrySet().stream()
                    .collect(toMap(Map.Entry::getKey, e -> e.getValue().get()));
        } else {
            AtomicInteger bet = bets.get(car);
            if (bet != null) {
                return Map.of(car, bet.get());
            }
        }

        return Map.of("error", 0);
    }

    public boolean containsCar(String car) {
        return bets.containsKey(car);
    }
}
