import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(name = "MyBookingsServlet", urlPatterns = {"/MyBookingsServlet"})
public class MyBookingsServlet extends HttpServlet {

    String dbURL = "jdbc:derby://localhost:1527/CarRentalDB";
    String dbUser = "owner";
    String dbPassword = "owner";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("customerId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        int customerId = (Integer) session.getAttribute("customerId");
        List<String[]> bookingList = new ArrayList<>();
        double depositPercent = 20.0; // default

        try {
            Class.forName("org.apache.derby.jdbc.ClientDriver");
            try (Connection conn = DriverManager.getConnection(dbURL, dbUser, dbPassword)) {

                // Fetch deposit percentage from Configuration
                PreparedStatement cfgStmt = conn.prepareStatement("SELECT depositPercent FROM Configuration WHERE configID = 1");
                ResultSet cfgRs = cfgStmt.executeQuery();
                if (cfgRs.next()) depositPercent = cfgRs.getDouble("depositPercent");

                String sql = "SELECT b.bookingID, v.model, b.startDate, b.endDate, b.pickupLocation, b.status, b.addOns, b.totalAmount, b.depositAmount " +
                             "FROM Booking b JOIN Vehicle v ON b.vehicleID = v.vehicleID " +
                             "WHERE b.customerID = ? ORDER BY b.bookingID DESC";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, customerId);
                ResultSet rs = pstmt.executeQuery();

                while (rs.next()) {
                    String[] b = new String[9];
                    b[0] = String.valueOf(rs.getInt("bookingID"));
                    b[1] = rs.getString("model");
                    b[2] = String.valueOf(rs.getDate("startDate"));
                    b[3] = String.valueOf(rs.getDate("endDate"));
                    b[4] = rs.getString("pickupLocation");
                    b[5] = rs.getString("status");
                    b[6] = rs.getString("addOns");
                    b[7] = String.format("%.2f", rs.getDouble("totalAmount"));
                    b[8] = String.format("%.2f", rs.getDouble("depositAmount"));
                    bookingList.add(b);
                }
            }
        } catch (Exception e) {
            request.setAttribute("error", "Database Error: " + e.getMessage());
        }

        request.setAttribute("bookingList", bookingList);
        request.setAttribute("depositPercent", depositPercent);
        request.getRequestDispatcher("my_bookings.jsp").forward(request, response);
    }
}