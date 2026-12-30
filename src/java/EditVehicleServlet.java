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

@WebServlet(name = "EditVehicleServlet", urlPatterns = {"/EditVehicleServlet"})
public class EditVehicleServlet extends HttpServlet {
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
                String sql = "SELECT * FROM Vehicle WHERE vehicleID = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, id);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    request.setAttribute("id", id);
                    request.setAttribute("brand", rs.getString("brand"));
                    request.setAttribute("model", rs.getString("model"));
                    request.setAttribute("carType", rs.getString("carType"));
                    request.setAttribute("plateNo", rs.getString("plateNo"));
                    request.setAttribute("noSeat", rs.getInt("noSeat"));
                    request.setAttribute("mileage", rs.getInt("mileage"));
                    request.setAttribute("maintenanceStatus", rs.getString("maintenanceStatus"));
                    request.setAttribute("dailyRate", rs.getDouble("dailyRate"));
                    request.getRequestDispatcher("edit_vehicle.jsp").forward(request, response);
                    return;
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        response.sendRedirect("VehicleListServlet");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        String brand = request.getParameter("brand");
        String model = request.getParameter("model");
        String carType = request.getParameter("carType");
        String plateNo = request.getParameter("plateNo");
        int noSeat = Integer.parseInt(request.getParameter("noSeat"));
        int mileage = Integer.parseInt(request.getParameter("mileage"));
        String status = request.getParameter("maintenanceStatus");
        double dailyRate = Double.parseDouble(request.getParameter("dailyRate"));

        try {
            Class.forName("org.apache.derby.jdbc.ClientDriver");
            try (Connection conn = DriverManager.getConnection(dbURL, dbUser, dbPassword)) {
                String sql = "UPDATE Vehicle SET brand=?, model=?, carType=?, plateNo=?, noSeat=?, mileage=?, maintenanceStatus=?, dailyRate=? WHERE vehicleID=?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, brand);
                pstmt.setString(2, model);
                pstmt.setString(3, carType);
                pstmt.setString(4, plateNo);
                pstmt.setInt(5, noSeat);
                pstmt.setInt(6, mileage);
                pstmt.setString(7, status);
                pstmt.setDouble(8, dailyRate);
                pstmt.setInt(9, id);
                pstmt.executeUpdate();
            }
            String staffName = (String) request.getSession().getAttribute("staffName");
            ActivityLogUtil.log(staffName, "Updated vehicle ID: " + id + " (" + plateNo + ")");
        } catch (Exception e) { e.printStackTrace(); }
        response.sendRedirect("VehicleListServlet");
    }
}