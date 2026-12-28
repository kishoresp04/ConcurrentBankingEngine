package com.banking;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
public final class DBConnection {
 private static String env(String k, String d) { String v=System.getenv(k); return v==null?d:v; }
 private static final String URL=env("BANKING_DB_URL","jdbc:mysql://localhost:3306/banking_system");
 private static final String USER=env("BANKING_DB_USER","root");
 private static final String PASSWORD=env("BANKING_DB_PASSWORD","");
 private DBConnection() {}
 public static Connection getConnection() throws SQLException { return DriverManager.getConnection(URL,USER,PASSWORD); }
}
