package com.banking.service;
import com.banking.model.BankTransaction;
import com.banking.repository.TransactionRepository;
import java.sql.SQLException;
import java.io.IOException;
import java.util.List;
public class TransactionService {
 private final TransactionRepository repo=new TransactionRepository();
 public List<BankTransaction> history(long id)throws SQLException{if(id<=0)throw new IllegalArgumentException("Account ID must be positive.");return repo.findByAccountId(id);}
 public void export(long id,String path)throws SQLException,IOException{if(id<=0||path==null||path.isBlank())throw new IllegalArgumentException("Valid account ID and path are required.");repo.exportCsv(id,path);}
}
