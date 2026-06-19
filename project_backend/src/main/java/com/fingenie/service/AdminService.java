package com.fingenie.service;

import com.fingenie.dto.UserDTO;
import com.fingenie.entity.LoanApplication;
import com.fingenie.entity.Transaction;
import com.fingenie.entity.User;
import com.fingenie.repository.LoanApplicationRepository;
import com.fingenie.repository.TransactionRepository;
import com.fingenie.repository.UserRepository;
import com.fingenie.service.interfaces.AdminServiceInterface;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AdminService implements AdminServiceInterface {

    private static final Logger logger = LoggerFactory.getLogger(AdminService.class);
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private LoanApplicationRepository loanApplicationRepository;

    @Autowired
    private AccountService accountService;

    @Override
    public Map<String, Object> getDashboard() {
        logger.info("Fetching admin dashboard");
        Map<String, Object> data = new HashMap<>();

        data.put("totalUsers", userRepository.count());

        Map<String, Object> accountData = accountService.getAdminDashboardData();
        data.put("totalAccounts", accountData.get("totalAccounts"));
        data.put("totalBalance", accountData.get("totalBalance"));

        List<Transaction> allTransactions = transactionRepository.findAll();
        data.put("totalTransactions", allTransactions.size());
        data.put("flaggedTransactions", transactionRepository.findByFlaggedTrue().size());

        List<LoanApplication> allLoans = loanApplicationRepository.findAll();
        long approvedLoans = allLoans.stream().filter(l -> l.getStatus() == LoanApplication.LoanStatus.APPROVED).count();
        long rejectedLoans = allLoans.stream().filter(l -> l.getStatus() == LoanApplication.LoanStatus.REJECTED).count();

        data.put("totalLoanApplications", allLoans.size());
        data.put("approvedLoans", approvedLoans);
        data.put("rejectedLoans", rejectedLoans);

        return data;
    }

    @Override
    public List<UserDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::toUserDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<LoanApplication> getAllLoans() {
        return loanApplicationRepository.findAll();
    }

    @Override
    public List<Transaction> getFlaggedTransactions() {
        return transactionRepository.findByFlaggedTrue();
    }

    private UserDTO toUserDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setFullName(user.getFullName());
        dto.setPhone(user.getPhone());
        dto.setRole(user.getRole().name());
        dto.setCreatedAt(user.getCreatedAt() != null ? user.getCreatedAt().format(FORMATTER) : null);
        return dto;
    }
}
