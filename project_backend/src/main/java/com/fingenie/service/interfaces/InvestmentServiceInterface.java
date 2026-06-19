package com.fingenie.service.interfaces;

import com.fingenie.entity.Investment;

import java.util.List;
import java.util.Map;

public interface InvestmentServiceInterface {
    String determineRiskProfile(int age, double monthlyIncome, double monthlySavings);
    List<Map<String, Object>> recommendFunds(String riskProfile);
    Map<String, Object> getSavingsRecommendation(double monthlyIncome);
    List<Investment> getUserInvestments(Long userId);
    Investment addInvestment(Investment investment);
    Map<String, Object> getPortfolioAnalytics(Long userId);
}
