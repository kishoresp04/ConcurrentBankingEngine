package com.banking.model;
import java.math.BigDecimal;
import java.time.LocalDateTime;
public class BankTransaction {
 private final long transactionId,senderAccountId,receiverAccountId; private final BigDecimal amount; private final String status; private final LocalDateTime createdAt;
 public BankTransaction(long tx,long sender,long receiver,BigDecimal amount,String status,LocalDateTime createdAt){this.transactionId=tx;this.senderAccountId=sender;this.receiverAccountId=receiver;this.amount=amount;this.status=status;this.createdAt=createdAt;}
 public long getTransactionId(){return transactionId;} public long getSenderAccountId(){return senderAccountId;}
 public long getReceiverAccountId(){return receiverAccountId;} public BigDecimal getAmount(){return amount;}
 public String getStatus(){return status;} public LocalDateTime getCreatedAt(){return createdAt;}
}
