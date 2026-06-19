package com.fingenie.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.fingenie.repository.InvestmentRepository;
import com.fingenie.entity.Investment;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InvestmentServiceTest {

    @Mock
    private InvestmentRepository investmentRepository;

    @InjectMocks
    private InvestmentService investmentService;

    @Test
    void determineRiskProfile_YoungHighSavings_HighRisk() {
        String profile = investmentService.determineRiskProfile(25, 50000, 25000);
        assertEquals("HIGH", profile);
    }

    @Test
    void determineRiskProfile_OldLowSavings_LowRisk() {
        String profile = investmentService.determineRiskProfile(55, 30000, 3000);
        assertEquals("LOW", profile);
    }

    @Test
    void determineRiskProfile_MiddleAgeMediumSavings_MediumRisk() {
        String profile = investmentService.determineRiskProfile(35, 50000, 12000);
        assertEquals("MEDIUM", profile);
    }

    @Test
    void recommendFunds_MediumProfile_ReturnsMediumFunds() {
        List<Map<String, Object>> funds = investmentService.recommendFunds("MEDIUM");
        assertFalse(funds.isEmpty());
        boolean hasMedium = funds.stream().anyMatch(f -> "MEDIUM".equals(f.get("riskLevel")));
        assertTrue(hasMedium, "Should include medium risk funds");
    }

    @Test
    void getSavingsRecommendation_Follows50_30_20Rule() {
        Map<String, Object> plan = investmentService.getSavingsRecommendation(100000);
        assertEquals(50000.0, plan.get("essentialExpenses"));
        assertEquals(30000.0, plan.get("discretionarySpending"));
        assertEquals(20000.0, plan.get("recommendedSavings"));
        assertEquals(14000.0, plan.get("recommendedSIP"));
        assertEquals(6000.0, plan.get("emergencyFund"));
    }

    @Test
    void getPortfolioAnalytics_EmptyInvestments_ReturnsZeros() {
        when(investmentRepository.findByUserId(1L)).thenReturn(Arrays.asList());
        Map<String, Object> analytics = investmentService.getPortfolioAnalytics(1L);
        assertEquals(0.0, analytics.get("totalInvested"));
        assertEquals(0, analytics.get("numberOfInvestments"));
    }
}
