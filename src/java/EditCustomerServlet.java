import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "EditCustomerServlet", urlPatterns = {"/EditCustomerServlet"})
public class EditCustomerServlet extends HttpServlet {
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
                String sql = "SELECT * FROM Customer WHERE customerID = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, id);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    request.setAttribute("id", id);
                    request.setAttribute("name", rs.getString("name"));
                    request.setAttribute("icNo", rs.getString("icNo"));
                    request.setAttribute("phoneNo", rs.getString("phoneNo"));
                    request.setAttribute("licenseNo", rs.getString("licenseNo"));
                    request.setAttribute("password", rs.getString("password"));
                    request.getRequestDispatcher("edit_customer.jsp").forward(request, response);
                    return;
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        response.sendRedirect("CustomerListServlet");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = Integer.parseInt(request.getParameter("id"));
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
                pstmt.setInt(6, id);
                pstmt.executeUpdate();
            }
            String staffName = (String) request.getSession().getAttribute("staffName");
            ActivityLogUtil.log(staffName, "Updated customer ID: " + id + " (" + name + ")");
        } catch (Exception e) { e.printStackTrace(); }
        response.sendRedirect("CustomerListServlet");
    }
}