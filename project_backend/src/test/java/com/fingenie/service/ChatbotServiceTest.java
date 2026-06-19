package com.fingenie.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ChatbotServiceTest {

    @InjectMocks
    private ChatbotService chatbotService;

    @Test
    void processQuery_BalanceKeyword_ReturnsBalanceResponse() {
        Map<String, Object> response = chatbotService.processQuery("What is my balance?");
        assertNotNull(response.get("reply"));
        assertFalse((Boolean) response.get("escalated"));
        assertTrue(response.get("reply").toString().toLowerCase().contains("balance"));
    }

    @Test
    void processQuery_TransferKeyword_ReturnsTransferResponse() {
        Map<String, Object> response = chatbotService.processQuery("How do I transfer money?");
        assertNotNull(response.get("reply"));
        assertFalse((Boolean) response.get("escalated"));
    }

    @Test
    void processQuery_LoanKeyword_ReturnsLoanResponse() {
        Map<String, Object> response = chatbotService.processQuery("Tell me about loans");
        assertFalse((Boolean) response.get("escalated"));
    }

    @Test
    void processQuery_HelloKeyword_ReturnsGreeting() {
        Map<String, Object> response = chatbotService.processQuery("Hello");
        assertFalse((Boolean) response.get("escalated"));
        assertTrue(response.get("reply").toString().contains("FinGenie"));
    }

    @Test
    void processQuery_UnknownQuery_EscalatesToSupport() {
        Map<String, Object> response = chatbotService.processQuery("xyzzy12345 unknown");
        assertTrue((Boolean) response.get("escalated"));
        assertTrue(response.get("reply").toString().contains("support"));
    }
}
