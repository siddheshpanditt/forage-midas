package com.jpmc.midascore.component;

import com.jpmc.midascore.entity.TransactionRecord;
import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.foundation.Incentive;
import com.jpmc.midascore.foundation.Transaction;
import com.jpmc.midascore.repository.TransactionRepository;
import com.jpmc.midascore.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

@Service
public class TransactionService {
    
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final RestTemplate restTemplate;
    
    public TransactionService(UserRepository userRepository, TransactionRepository transactionRepository, RestTemplate restTemplate) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
        this.restTemplate = restTemplate;
    }
    
    @Transactional
    public void processTransaction(Transaction transaction) {
        // Validate users exist
        UserRecord sender = userRepository.findById(transaction.getSenderId());
        UserRecord recipient = userRepository.findById(transaction.getRecipientId());
        
        if (sender == null || recipient == null) {
            return; // Skip invalid transactions
        }
        
        // Validate sender has sufficient balance
        if (sender.getBalance().getAmount() < transaction.getAmount()) {
            return; // Skip insufficient balance transactions
        }
        
        // Update balances
        sender.getBalance().withdraw(transaction.getAmount());
        recipient.getBalance().deposit(transaction.getAmount());
        
        // Get incentive
        float incentiveAmount = 0;
        try {
            Incentive incentive = restTemplate.postForObject("http://localhost:8080/incentive", transaction, Incentive.class);
            if (incentive != null) {
                incentiveAmount = incentive.getAmount();
                recipient.getBalance().deposit(incentiveAmount);
            }
        } catch (Exception e) {
            // Continue without incentive if API fails
        }
        
        // Save users
        userRepository.save(sender);
        userRepository.save(recipient);
        
        // Save transaction record
        TransactionRecord record = new TransactionRecord(transaction.getAmount(), sender, recipient);
        record.setIncentiveAmount(incentiveAmount);
        transactionRepository.save(record);
    }
}