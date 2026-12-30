import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "CustomerSignupServlet", urlPatterns = {"/CustomerSignupServlet"})
public class CustomerSignupServlet extends HttpServlet {

    String dbURL = "jdbc:derby://localhost:1527/CarRentalDB";
    String dbUser = "owner";
    String dbPassword = "owner";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String name = request.getParameter("name");
        String icNo = request.getParameter("icNo");
        String phoneNo = request.getParameter("phoneNo");
        String licenseNo = request.getParameter("licenseNo");
        String password = request.getParameter("password");

        try {
            Class.forName("org.apache.derby.jdbc.ClientDriver");
            try (Connection conn = DriverManager.getConnection(dbURL, dbUser, dbPassword)) {
                // Include email as placeholder to avoid NOT NULL constraint errors
                String sql = "INSERT INTO Customer (name, icNo, phoneNo, licenseNo, password, email) VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, name);
                pstmt.setString(2, icNo);
                pstmt.setString(3, phoneNo);
                pstmt.setString(4, licenseNo);
                pstmt.setString(5, password);
                pstmt.setString(6, icNo + "@customer.local");
                pstmt.executeUpdate();
            }
            response.sendRedirect("login.jsp?signup=success");
        } catch (Exception e) {
            request.setAttribute("error", "Sign up failed: " + e.getMessage());
            request.getRequestDispatcher("signup.jsp").forward(request, response);
        }
    }
}