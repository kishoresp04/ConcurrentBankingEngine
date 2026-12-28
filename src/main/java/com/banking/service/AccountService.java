package com.banking.service;
import com.banking.model.*;
import com.banking.repository.AccountRepository;
import java.math.BigDecimal;
import java.sql.SQLException;
public class AccountService {
 private final AccountRepository repo=new AccountRepository();
 public Account createAccount(String name,BigDecimal opening)throws SQLException{if(name==null||name.isBlank())throw new IllegalArgumentException("Name is required.");nonNegative(opening);return repo.createAccount(name.trim(),opening);}
 public Account getAccount(long id)throws SQLException{if(id<=0)throw new IllegalArgumentException("Account ID must be positive.");Account a=repo.findById(id);if(a==null)throw new IllegalArgumentException("Account not found.");return a;}
 public boolean rename(long id,String name)throws SQLException{if(id<=0||name==null||name.isBlank())throw new IllegalArgumentException("Valid ID and name are required.");return repo.rename(id,name.trim());}
 public boolean deposit(long id,BigDecimal amount)throws SQLException{if(id<=0)throw new IllegalArgumentException("Account ID must be positive.");positive(amount);return repo.deposit(id,amount);}
 public TransferResult transfer(long s,long r,BigDecimal a)throws SQLException{if(s<=0||r<=0||s==r)throw new IllegalArgumentException("Use two different positive account IDs.");positive(a);return repo.transfer(s,r,a);}
 private void positive(BigDecimal a){if(a==null||a.compareTo(BigDecimal.ZERO)<=0)throw new IllegalArgumentException("Amount must be greater than zero.");}
 private void nonNegative(BigDecimal a){if(a==null||a.compareTo(BigDecimal.ZERO)<0)throw new IllegalArgumentException("Opening deposit cannot be negative.");}
}
