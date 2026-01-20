package com.jpmc.midascore.component;

import com.jpmc.midascore.foundation.Transaction;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class TransactionConsumer {
    
    private final TransactionService transactionService;
    
    public TransactionConsumer(TransactionService transactionService) {
        this.transactionService = transactionService;
    }
    
    @KafkaListener(topics = "${general.kafka-topic}", groupId = "midas-core-group")
    public void listen(Transaction transaction) {
        // Task 2: Just receive and allow debugger inspection
        System.out.println("Received transaction: " + transaction);
        
        // Task 3+: Process the transaction
        transactionService.processTransaction(transaction);
    }
}