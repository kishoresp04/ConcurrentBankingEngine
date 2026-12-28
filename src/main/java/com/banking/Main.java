package com.banking;
import com.banking.model.*;
import com.banking.service.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.*;
public class Main {
 public static void main(String[] args){
  AccountService accounts=new AccountService();TransactionService transactions=new TransactionService();
  try(Scanner sc=new Scanner(System.in)){boolean run=true;while(run){
   System.out.println("\n===== CONCURRENT BANKING & LEDGER ENGINE =====");
   System.out.println("1 Create Account | 2 Check Account | 3 Deposit | 4 Transfer");
   System.out.println("5 Transaction History | 6 Export CSV | 7 Update Name");
   System.out.println("8 Concurrent Transfer Test | 0 Exit");
   System.out.print("Choose: ");String choice=sc.nextLine().trim();
   try{switch(choice){
    case "1"->{System.out.print("Holder name: ");String n=sc.nextLine();System.out.print("Opening deposit: ");Account a=accounts.createAccount(n,new BigDecimal(sc.nextLine().trim()));System.out.println("Created account ID "+a.getAccountId()+" balance "+a.getBalance());}
    case "2"->{System.out.print("Account ID: ");Account a=accounts.getAccount(Long.parseLong(sc.nextLine().trim()));System.out.println("ID "+a.getAccountId()+" | "+a.getAccountHolder()+" | Rs."+a.getBalance()+" | "+a.getStatus());}
    case "3"->{System.out.print("Account ID: ");long id=Long.parseLong(sc.nextLine().trim());System.out.print("Amount: ");System.out.println(accounts.deposit(id,new BigDecimal(sc.nextLine().trim()))?"Deposit successful.":"Account not found or inactive.");}
    case "4"->{System.out.print("Sender ID: ");long s=Long.parseLong(sc.nextLine().trim());System.out.print("Receiver ID: ");long r=Long.parseLong(sc.nextLine().trim());System.out.print("Amount: ");TransferResult x=accounts.transfer(s,r,new BigDecimal(sc.nextLine().trim()));System.out.println(switch(x){case SUCCESS->"Transfer successful; ledger saved.";case ACCOUNT_NOT_FOUND_OR_INACTIVE->"Account not found or inactive.";case INSUFFICIENT_BALANCE->"Insufficient balance.";case FRAUD_BLOCKED->"FRAUD BLOCK: fourth high-value transfer in 60 seconds. Alert saved.";});}
    case "5"->{System.out.print("Account ID: ");long id=Long.parseLong(sc.nextLine().trim());List<BankTransaction> rows=transactions.history(id);if(rows.isEmpty())System.out.println("No transactions found.");for(BankTransaction t:rows){boolean d=t.getSenderAccountId()==id;System.out.printf("TX %d | %s | other account %d | Rs.%s | %s | %s%n",t.getTransactionId(),d?"DEBIT":"CREDIT",d?t.getReceiverAccountId():t.getSenderAccountId(),t.getAmount(),t.getStatus(),t.getCreatedAt());}}
    case "6"->{System.out.print("Account ID: ");long id=Long.parseLong(sc.nextLine().trim());System.out.print("CSV filename/path: ");String p=sc.nextLine().trim();transactions.export(id,p);System.out.println("CSV saved to "+p);}
    case "7"->{System.out.print("Account ID: ");long id=Long.parseLong(sc.nextLine().trim());System.out.print("New name: ");System.out.println(accounts.rename(id,sc.nextLine())?"Name updated.":"Account not found.");}
    case "8"->{System.out.print("Sender ID: ");long sender=Long.parseLong(sc.nextLine().trim());System.out.print("Receiver ID: ");long receiver=Long.parseLong(sc.nextLine().trim());System.out.print("Amount per transfer: ");BigDecimal amount=new BigDecimal(sc.nextLine().trim());System.out.print("Number of transfers (e.g. 50): ");int count=Integer.parseInt(sc.nextLine().trim());System.out.print("Worker threads (e.g. 10): ");int workers=Integer.parseInt(sc.nextLine().trim());var summary=new ConcurrentTransferSimulator().run(sender,receiver,amount,count,workers);System.out.println("Requested: "+summary.requested()+" | Successful: "+summary.successful()+" | Rejected: "+summary.rejected()+" | Fraud blocked: "+summary.fraudBlocked());}
    case "0"->run=false;default->System.out.println("Invalid option.");
   }}catch(IllegalArgumentException e){System.out.println("Input error: "+e.getMessage());}catch(SQLException e){System.out.println("Database error: "+e.getMessage());}catch(java.io.IOException e){System.out.println("File error: "+e.getMessage());}catch(InterruptedException e){Thread.currentThread().interrupt();System.out.println("Concurrent test interrupted.");}
  }}System.out.println("Application closed.");
 }
}
