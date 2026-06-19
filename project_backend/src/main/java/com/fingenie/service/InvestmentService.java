package com.fingenie.service;

import com.fingenie.service.interfaces.InvestmentServiceInterface;
import com.fingenie.entity.Investment;
import com.fingenie.repository.InvestmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI Investment Advisor.
 * Provides mutual fund suggestions and savings recommendations
 * based on a simple risk-profile model (rule-based, simulating an AI recommender).
 */
@Service
public class InvestmentService implements InvestmentServiceInterface {

    private static final Logger logger = LoggerFactory.getLogger(InvestmentService.class);

    @Autowired
    private InvestmentRepository investmentRepository;

    // Static catalogue of sample mutual funds, categorized by risk
    private static final List<Map<String, Object>> FUND_CATALOGUE = new ArrayList<>();

    static {
        FUND_CATALOGUE.add(fund("HDFC Liquid Fund", "Debt", "LOW", 6.5));
        FUND_CATALOGUE.add(fund("SBI Magnum Gilt Fund", "Debt", "LOW", 7.2));
        FUND_CATALOGUE.add(fund("ICICI Prudential Balanced Advantage", "Hybrid", "MEDIUM", 10.5));
        FUND_CATALOGUE.add(fund("Axis Equity Hybrid Fund", "Hybrid", "MEDIUM", 11.2));
        FUND_CATALOGUE.add(fund("Mirae Asset Large Cap Fund", "Equity", "MEDIUM", 13.0));
        FUND_CATALOGUE.add(fund("Quant Small Cap Fund", "Equity", "HIGH", 18.5));
        FUND_CATALOGUE.add(fund("Nippon India Growth Fund", "Equity", "HIGH", 16.8));
    }

    private static Map<String, Object> fund(String name, String type, String risk, double cagr) {
        Map<String, Object> m = new HashMap<>();
        m.put("fundName", name);
        m.put("fundType", type);
        m.put("riskLevel", risk);
        m.put("expectedCagr", cagr);
        return m;
    }

    @Override
    public String determineRiskProfile(int age, double monthlyIncome, double monthlySavings) {
        logger.info("Determining risk profile for age={}, income={}, savings={}", age, monthlyIncome, monthlySavings);
        double savingsRatio = monthlyIncome > 0 ? monthlySavings / monthlyIncome : 0;

        int score = 0;

        // Age factor: younger investors can take more risk
        if (age < 30) score += 2;
        else if (age < 45) score += 1;
        else score += 0;

        // Savings ratio factor: higher disposable income = higher risk tolerance
        if (savingsRatio > 0.4) score += 2;
        else if (savingsRatio > 0.2) score += 1;

        String riskProfile;
        if (score >= 3) riskProfile = "HIGH";
        else if (score >= 1) riskProfile = "MEDIUM";
        else riskProfile = "LOW";

        logger.info("Risk profile determined: {}", riskProfile);
        return riskProfile;
    }

    @Override
    public List<Map<String, Object>> recommendFunds(String riskProfile) {
        List<Map<String, Object>> recommendations = new ArrayList<>();
        for (Map<String, Object> f : FUND_CATALOGUE) {
            if (f.get("riskLevel").equals(riskProfile)) {
                recommendations.add(f);
            }
        }
        // Always include at least one low-risk option for diversification
        if (!riskProfile.equals("LOW")) {
            for (Map<String, Object> f : FUND_CATALOGUE) {
                if (f.get("riskLevel").equals("LOW")) {
                    recommendations.add(f);
                    break;
                }
            }
        }
        recommendations.sort((a, b) -> Double.compare((double) b.get("expectedCagr"), (double) a.get("expectedCagr")));
        return recommendations;
    }

    @Override
    public Map<String, Object> getSavingsRecommendation(double monthlyIncome) {
        Map<String, Object> result = new HashMap<>();
        double needs = monthlyIncome * 0.50;
        double wants = monthlyIncome * 0.30;
        double savings = monthlyIncome * 0.20;

        result.put("essentialExpenses", needs);
        result.put("discretionarySpending", wants);
        result.put("recommendedSavings", savings);
        result.put("recommendedSIP", savings * 0.7);
        result.put("emergencyFund", savings * 0.3);
        result.put("note", "Based on the 50/30/20 budgeting rule: 50% needs, 30% wants, 20% savings.");
        return result;
    }

    @Override
    public List<Investment> getUserInvestments(Long userId) {
        return investmentRepository.findByUserId(userId);
    }

    @Override
    public Investment addInvestment(Investment investment) {
        return investmentRepository.save(investment);
    }

    @Override
    public Map<String, Object> getPortfolioAnalytics(Long userId) {
        List<Investment> investments = investmentRepository.findByUserId(userId);
        Map<String, Object> analytics = new HashMap<>();

        double totalInvested = 0, totalCurrent = 0;
        Map<String, Double> riskDistribution = new HashMap<>();
        riskDistribution.put("LOW", 0.0);
        riskDistribution.put("MEDIUM", 0.0);
        riskDistribution.put("HIGH", 0.0);

        for (Investment inv : investments) {
            double invested = inv.getInvestedAmount().doubleValue();
            double current = inv.getCurrentValue() != null ? inv.getCurrentValue().doubleValue() : invested;
            totalInvested += invested;
            totalCurrent += current;
            riskDistribution.merge(inv.getRiskLevel().name(), invested, Double::sum);
        }

        analytics.put("totalInvested", totalInvested);
        analytics.put("currentValue", totalCurrent);
        analytics.put("overallReturn", totalInvested > 0 ? ((totalCurrent - totalInvested) / totalInvested) * 100 : 0);
        analytics.put("riskDistribution", riskDistribution);
        analytics.put("numberOfInvestments", investments.size());
        return analytics;
    }
}
