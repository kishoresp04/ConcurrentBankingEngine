package com.banking.repository;
import com.banking.DBConnection;
import com.banking.model.BankTransaction;
import java.sql.*;
import java.util.*;
import java.nio.file.*;
import java.io.IOException;
public class TransactionRepository {
 public List<BankTransaction> findByAccountId(long id)throws SQLException{
  String sql="SELECT transaction_id,sender_account_id,receiver_account_id,amount,status,created_at FROM transactions WHERE sender_account_id=? OR receiver_account_id=? ORDER BY created_at DESC,transaction_id DESC";
  List<BankTransaction> list=new ArrayList<>();
  try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement(sql)){
   p.setLong(1,id);p.setLong(2,id);try(ResultSet r=p.executeQuery()){while(r.next())list.add(new BankTransaction(r.getLong(1),r.getLong(2),r.getLong(3),r.getBigDecimal(4),r.getString(5),r.getTimestamp(6).toLocalDateTime()));}
  }return list;
 }
 public void exportCsv(long id,String file)throws SQLException,IOException{
  List<BankTransaction> list=findByAccountId(id);
  try(var w=Files.newBufferedWriter(Path.of(file))){
   w.write("transaction_id,type,other_account,amount,status,created_at");w.newLine();
   for(BankTransaction t:list){boolean debit=t.getSenderAccountId()==id;long other=debit?t.getReceiverAccountId():t.getSenderAccountId();
    w.write(t.getTransactionId()+","+(debit?"DEBIT":"CREDIT")+","+other+","+t.getAmount().toPlainString()+","+t.getStatus()+","+t.getCreatedAt());w.newLine();}
  }
 }
}
