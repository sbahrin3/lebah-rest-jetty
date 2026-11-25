package lebah.db.entity;

import java.sql.Connection;
import java.sql.DriverManager;

public class Db {
	
	public static Connection connection;
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String URL = "jdbc:mysql://localhost:3307/qard?serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "sbahrin1234";
    
    
    static {
        try {
        	System.out.println("Initializing Database.");
            Class.forName(DRIVER);
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Database is OK.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public Db() {
    	
    }
    
    
    

}
