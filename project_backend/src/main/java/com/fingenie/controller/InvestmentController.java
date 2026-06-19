package com.fingenie.controller;

import com.fingenie.entity.Investment;
import com.fingenie.service.InvestmentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/investments")
public class InvestmentController {

    @Autowired
    private InvestmentService investmentService;

    @GetMapping("/recommendations")
    public ResponseEntity<?> getRecommendations(
            @RequestParam int age,
            @RequestParam double monthlyIncome,
            @RequestParam double monthlySavings) {

        String riskProfile = investmentService.determineRiskProfile(age, monthlyIncome, monthlySavings);
        List<Map<String, Object>> funds = investmentService.recommendFunds(riskProfile);

        return ResponseEntity.ok(Map.of(
                "riskProfile", riskProfile,
                "recommendedFunds", funds
        ));
    }

    @GetMapping("/savings-plan")
    public ResponseEntity<?> getSavingsPlan(@RequestParam double monthlyIncome) {
        return ResponseEntity.ok(investmentService.getSavingsRecommendation(monthlyIncome));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Investment>> getUserInvestments(@PathVariable Long userId) {
        return ResponseEntity.ok(investmentService.getUserInvestments(userId));
    }

    @PostMapping
    public ResponseEntity<Investment> addInvestment(@Valid @RequestBody Investment investment) {
        return ResponseEntity.ok(investmentService.addInvestment(investment));
    }

    @GetMapping("/portfolio/{userId}")
    public ResponseEntity<Map<String, Object>> getPortfolioAnalytics(@PathVariable Long userId) {
        return ResponseEntity.ok(investmentService.getPortfolioAnalytics(userId));
    }
}
