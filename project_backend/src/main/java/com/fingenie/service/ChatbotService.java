package com.fingenie.service;

import com.fingenie.service.interfaces.ChatbotServiceInterface;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * AI Chat Banking Assistant.
 * Simple NLP-based intent matching (keyword/rule based) that simulates
 * an AI chatbot answering common banking FAQs and escalating when needed.
 */
@Service
public class ChatbotService implements ChatbotServiceInterface {

    private static final Logger logger = LoggerFactory.getLogger(ChatbotService.class);

    private final Map<String, String> faqResponses = new HashMap<>();

    public ChatbotService() {
        faqResponses.put("balance", "You can check your account balance on the Banking Dashboard. It updates in real-time after every transaction.");
        faqResponses.put("transfer", "To transfer money, go to Transactions > New Transaction, select 'Transfer', enter the recipient's account number and amount.");
        faqResponses.put("loan", "You can apply for a loan from the Loan Prediction Dashboard. Our AI model will instantly assess your eligibility based on income, credit score, and existing EMIs.");
        faqResponses.put("emi", "EMI is calculated using the reducing balance method at 10% annual interest. You can view the EMI estimate before submitting a loan application.");
        faqResponses.put("fraud", "Our AI Fraud Detection Engine continuously monitors your transactions for unusual patterns and flags suspicious activity automatically.");
        faqResponses.put("investment", "Visit the AI Investment Panel to get personalized mutual fund suggestions based on your risk profile.");
        faqResponses.put("password", "To reset your password, please contact support or use the 'Forgot Password' option on the login screen.");
        faqResponses.put("account", "Your savings account was automatically created when you registered. You can view your account number on the dashboard.");
        faqResponses.put("interest rate", "Our personal loans currently carry an annual interest rate of 10%, used for all EMI calculations.");
        faqResponses.put("hello", "Hello! I'm FinGenie, your AI banking assistant. How can I help you today?");
        faqResponses.put("hi", "Hi there! I'm FinGenie. Ask me about your balance, transfers, loans, or investments.");
    }

    @Override
    public Map<String, Object> processQuery(String query) {
        logger.info("Processing chatbot query: {}", query);
        Map<String, Object> response = new HashMap<>();
        String lowerQuery = query.toLowerCase();

        for (Map.Entry<String, String> entry : faqResponses.entrySet()) {
            if (lowerQuery.contains(entry.getKey())) {
                response.put("reply", entry.getValue());
                response.put("escalated", false);
                return response;
            }
        }

        // No match found -> escalate to human support
        response.put("reply", "I'm not fully sure about that. I've escalated your query to our support team, and they will get back to you shortly. " +
                "Meanwhile, you can check the Banking FAQs section for common topics.");
        response.put("escalated", true);
        logger.info("Query escalated to support: {}", query);
        return response;
    }
}
