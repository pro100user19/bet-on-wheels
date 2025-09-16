package com.pro100user.task.bet_on_wheels.controller;

import com.pro100user.task.bet_on_wheels.model.BetRequest;
import com.pro100user.task.bet_on_wheels.service.BetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/bets")
@RequiredArgsConstructor
public class BetController {

    private final BetService betService;

    @GetMapping
    public Map<String, Integer> getBets(@RequestParam(required = false) String car) {
        return betService.getBets(car);
    }

    @PostMapping("/place")
    public String placeBet(@Valid @RequestBody BetRequest request) {
        if (!betService.containsCar(request.car())) {
            return "Unknown car";
        }
        betService.placeBet(request.car(), request.amount());
        return "Bet placed: " + request.amount() + "$ on " + request.car();
    }
}
