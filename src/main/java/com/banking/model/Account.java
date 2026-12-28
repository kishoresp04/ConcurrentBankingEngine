package com.banking.model;
import java.math.BigDecimal;
public class Account {
 private final long accountId; private final String accountHolder; private final BigDecimal balance; private final String status;
 public Account(long id,String holder,BigDecimal balance,String status){this.accountId=id;this.accountHolder=holder;this.balance=balance;this.status=status;}
 public long getAccountId(){return accountId;} public String getAccountHolder(){return accountHolder;}
 public BigDecimal getBalance(){return balance;} public String getStatus(){return status;}
}
