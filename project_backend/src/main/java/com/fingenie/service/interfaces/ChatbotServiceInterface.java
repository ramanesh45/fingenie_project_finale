package com.fingenie.service.interfaces;

import java.util.Map;

public interface ChatbotServiceInterface {
    Map<String, Object> processQuery(String query);
}
