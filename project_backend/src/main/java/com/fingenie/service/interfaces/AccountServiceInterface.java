package com.fingenie.service.interfaces;

import com.fingenie.entity.Account;

import java.util.List;
import java.util.Map;

public interface AccountServiceInterface {
    List<Account> getAccountsByUser(Long userId);
    Account getAccount(Long id);
    Account createAccount(Long userId, String accountType);
    Map<String, Object> getAdminDashboardData();
}
