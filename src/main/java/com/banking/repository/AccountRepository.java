package com.banking.repository;

import com.banking.DBConnection;
import com.banking.model.Account;
import com.banking.model.TransferResult;
import java.math.BigDecimal;
import java.sql.*;

public class AccountRepository {
 public Account createAccount(String holder,BigDecimal balance) throws SQLException {
  String sql="INSERT INTO accounts(account_holder,balance) VALUES(?,?)";
  try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){
   p.setString(1,holder);p.setBigDecimal(2,balance);p.executeUpdate();
   try(ResultSet k=p.getGeneratedKeys()){if(!k.next())throw new SQLException("No account ID generated.");return findById(k.getLong(1));}
  }
 }
 public Account findById(long id)throws SQLException{
  try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement("SELECT account_id,account_holder,balance,status FROM accounts WHERE account_id=?")){
   p.setLong(1,id);try(ResultSet r=p.executeQuery()){return r.next()?new Account(r.getLong(1),r.getString(2),r.getBigDecimal(3),r.getString(4)):null;}
  }
 }
 public boolean rename(long id,String name)throws SQLException{
  try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement("UPDATE accounts SET account_holder=? WHERE account_id=?")){
   p.setString(1,name);p.setLong(2,id);return p.executeUpdate()==1;
  }
 }
 public boolean deposit(long id,BigDecimal amount)throws SQLException{
  try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement("UPDATE accounts SET balance=balance+? WHERE account_id=? AND status='ACTIVE'")){
   p.setBigDecimal(1,amount);p.setLong(2,id);return p.executeUpdate()==1;
  }
 }
 public TransferResult transfer(long sender,long receiver,BigDecimal amount)throws SQLException{
  String lock="SELECT account_id,balance,status FROM accounts WHERE account_id IN (?,?) ORDER BY account_id FOR UPDATE";
  String count="SELECT COUNT(*) FROM transactions WHERE sender_account_id=? AND amount>=100000.00 AND status='SUCCESS' AND created_at>=CURRENT_TIMESTAMP-INTERVAL 60 SECOND";
  String insertTx="INSERT INTO transactions(sender_account_id,receiver_account_id,amount,status) VALUES(?,?,?,?)";
  try(Connection c=DBConnection.getConnection()){
   c.setAutoCommit(false);
   try{
    BigDecimal balance=null;int found=0;boolean active=true;
    try(PreparedStatement p=c.prepareStatement(lock)){p.setLong(1,sender);p.setLong(2,receiver);try(ResultSet r=p.executeQuery()){while(r.next()){found++;long id=r.getLong("account_id");if(!"ACTIVE".equals(r.getString("status")))active=false;if(id==sender)balance=r.getBigDecimal("balance");}}}
    if(found!=2||!active||balance==null){c.rollback();return TransferResult.ACCOUNT_NOT_FOUND_OR_INACTIVE;}
    if(balance.compareTo(amount)<0){c.rollback();return TransferResult.INSUFFICIENT_BALANCE;}
    if(amount.compareTo(new BigDecimal("100000.00"))>=0){
     int previous;try(PreparedStatement p=c.prepareStatement(count)){p.setLong(1,sender);try(ResultSet r=p.executeQuery()){r.next();previous=r.getInt(1);}}
     if(previous>=3){
      long tx=insertTransaction(c,insertTx,sender,receiver,amount,"BLOCKED");
      try(PreparedStatement p=c.prepareStatement("INSERT INTO fraud_alerts(account_id,transaction_id,reason) VALUES(?,?,?)")){
       p.setLong(1,sender);p.setLong(2,tx);p.setString(3,"Fourth or later high-value transfer (>= INR 100000) within rolling 60 seconds.");p.executeUpdate();
      }
      c.commit();return TransferResult.FRAUD_BLOCKED;
     }
    }
    try(PreparedStatement p=c.prepareStatement("UPDATE accounts SET balance=balance-? WHERE account_id=? AND status='ACTIVE' AND balance>=?")){
     p.setBigDecimal(1,amount);p.setLong(2,sender);p.setBigDecimal(3,amount);if(p.executeUpdate()!=1)throw new SQLException("Sender debit failed.");
    }
    try(PreparedStatement p=c.prepareStatement("UPDATE accounts SET balance=balance+? WHERE account_id=? AND status='ACTIVE'")){
     p.setBigDecimal(1,amount);p.setLong(2,receiver);if(p.executeUpdate()!=1)throw new SQLException("Receiver credit failed.");
    }
    long tx=insertTransaction(c,insertTx,sender,receiver,amount,"SUCCESS");
    try(PreparedStatement p=c.prepareStatement("INSERT INTO ledger_entries(transaction_id,account_id,entry_type,amount) VALUES(?,?,?,?)")){
     p.setLong(1,tx);p.setLong(2,sender);p.setString(3,"DEBIT");p.setBigDecimal(4,amount);p.executeUpdate();
     p.setLong(1,tx);p.setLong(2,receiver);p.setString(3,"CREDIT");p.setBigDecimal(4,amount);p.executeUpdate();
    }
    c.commit();return TransferResult.SUCCESS;
   }catch(SQLException|RuntimeException e){c.rollback();throw e;}finally{c.setAutoCommit(true);}
  }
 }
 private long insertTransaction(Connection c,String sql,long s,long r,BigDecimal a,String status)throws SQLException{
  try(PreparedStatement p=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){
   p.setLong(1,s);p.setLong(2,r);p.setBigDecimal(3,a);p.setString(4,status);p.executeUpdate();
   try(ResultSet k=p.getGeneratedKeys()){if(!k.next())throw new SQLException("No transaction ID generated.");return k.getLong(1);}
  }
 }
}
