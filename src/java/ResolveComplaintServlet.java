import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "ResolveComplaintServlet", urlPatterns = {"/ResolveComplaintServlet"})
public class ResolveComplaintServlet extends HttpServlet {
    String dbURL = "jdbc:derby://localhost:1527/CarRentalDB";
    String dbUser = "owner";
    String dbPassword = "owner";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String idStr = request.getParameter("id");
        try {
            int id = Integer.parseInt(idStr);
            Class.forName("org.apache.derby.jdbc.ClientDriver");
            try (Connection conn = DriverManager.getConnection(dbURL, dbUser, dbPassword)) {
                String sql = "UPDATE Complaints SET status = 'Resolved' WHERE complaintID = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, id);
                pstmt.executeUpdate();
            }
            String staffName = (String) request.getSession().getAttribute("staffName");
            ActivityLogUtil.log(staffName, "Resolved complaint ID: " + id);
        } catch (Exception e) { e.printStackTrace(); }
        response.sendRedirect("ComplaintListServlet");
    }
}