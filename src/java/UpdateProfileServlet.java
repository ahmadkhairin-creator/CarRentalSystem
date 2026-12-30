import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(name = "UpdateProfileServlet", urlPatterns = {"/UpdateProfileServlet"})
public class UpdateProfileServlet extends HttpServlet {

    String dbURL = "jdbc:derby://localhost:1527/CarRentalDB";
    String dbUser = "owner";
    String dbPassword = "owner";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("customerId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        int customerId = (Integer) session.getAttribute("customerId");
        String name = request.getParameter("name");
        String icNo = request.getParameter("icNo");
        String phoneNo = request.getParameter("phoneNo");
        String licenseNo = request.getParameter("licenseNo");
        String password = request.getParameter("password");

        try {
            Class.forName("org.apache.derby.jdbc.ClientDriver");
            try (Connection conn = DriverManager.getConnection(dbURL, dbUser, dbPassword)) {
                String sql = "UPDATE Customer SET name=?, icNo=?, phoneNo=?, licenseNo=?, password=? WHERE customerID=?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, name);
                pstmt.setString(2, icNo);
                pstmt.setString(3, phoneNo);
                pstmt.setString(4, licenseNo);
                pstmt.setString(5, password);
                pstmt.setInt(6, customerId);
                pstmt.executeUpdate();
            }

            // Update session name in case it changed
            session.setAttribute("customerName", name);
            response.sendRedirect("ProfileServlet?updated=true");

        } catch (Exception e) {
            request.setAttribute("error", "Update failed: " + e.getMessage());
            request.getRequestDispatcher("profile.jsp").forward(request, response);
        }
    }
}