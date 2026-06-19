package com.fingenie.controller;

import com.fingenie.dto.LoanRequest;
import com.fingenie.entity.LoanApplication;
import com.fingenie.service.LoanService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    @Autowired
    private LoanService loanService;

    @PostMapping("/apply/{userId}")
    public ResponseEntity<LoanApplication> applyForLoan(@PathVariable Long userId, @Valid @RequestBody LoanRequest request) {
        return ResponseEntity.ok(loanService.applyForLoan(userId, request));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<LoanApplication>> getUserLoans(@PathVariable Long userId) {
        return ResponseEntity.ok(loanService.getLoansByUser(userId));
    }
}
