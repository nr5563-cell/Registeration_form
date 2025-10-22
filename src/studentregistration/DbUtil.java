package studentregistration;

import java.io.FileInputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

public class DbUtil {
    public static Connection getConnection() throws Exception {
        Properties p = new Properties();
        try (FileInputStream fis = new FileInputStream("db.properties")) {
            p.load(fis);
        }
        String url = p.getProperty("db.url","jdbc:mysql://localhost:3306/studentdb");
        String user = p.getProperty("db.user","root");
        String pass = p.getProperty("db.pass","password");
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(url, user, pass);
    }
}