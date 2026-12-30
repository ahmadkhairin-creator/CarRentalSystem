import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class ActivityLogUtil {

    private static final String dbURL = "jdbc:derby://localhost:1527/CarRentalDB";
    private static final String dbUser = "owner";
    private static final String dbPassword = "owner";

    public static void log(String staffName, String action) {
        try {
            Class.forName("org.apache.derby.jdbc.ClientDriver");
            try (Connection conn = DriverManager.getConnection(dbURL, dbUser, dbPassword)) {
                String sql = "INSERT INTO ActivityLog (staffName, action, timestamp) VALUES (?, ?, ?)";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, staffName != null ? staffName : "Unknown");
                pstmt.setString(2, action);
                pstmt.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
                pstmt.executeUpdate();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}