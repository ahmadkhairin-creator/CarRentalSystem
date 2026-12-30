import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.time.LocalDate;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

@WebServlet(name = "SubmitInspectionServlet", urlPatterns = {"/SubmitInspectionServlet"})
@MultipartConfig
public class SubmitInspectionServlet extends HttpServlet {
    String dbURL = "jdbc:derby://localhost:1527/CarRentalDB";
    String dbUser = "owner";
    String dbPassword = "owner";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int bookingId = Integer.parseInt(request.getParameter("bookingId"));
        String type = request.getParameter("type");
        int odometer = Integer.parseInt(request.getParameter("odometer"));
        String fuelLevel = request.getParameter("fuelLevel");
        String problems = request.getParameter("problems");
        boolean damageFound = "true".equalsIgnoreCase(request.getParameter("damageFound"));

        Part filePart = request.getPart("photo");
        String fileName = filePart.getSubmittedFileName();
        if (fileName != null) fileName = fileName.replace(" ", "_");

        String photoNameToSave = "";
        if (fileName != null && !fileName.isEmpty()) {
            String buildPath = getServletContext().getRealPath("");
            String projectPath = buildPath.replace("build" + File.separator + "web", "web");
            String uploadPath = projectPath + File.separator + "inspection_photos";
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) uploadDir.mkdir();

            try (InputStream inputStream = filePart.getInputStream();
                 FileOutputStream outputStream = new FileOutputStream(uploadPath + File.separator + fileName)) {
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) outputStream.write(buffer, 0, bytesRead);
            } catch (Exception e) { e.printStackTrace(); }
            photoNameToSave = fileName;
        }

        try {
            Class.forName("org.apache.derby.jdbc.ClientDriver");
            try (Connection conn = DriverManager.getConnection(dbURL, dbUser, dbPassword)) {
                String sql = "INSERT INTO Inspection (bookingID, type, odometer, fuelLevel, problems, damageFound, inspectionDate, photoName) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, bookingId);
                pstmt.setString(2, type);
                pstmt.setInt(3, odometer);
                pstmt.setString(4, fuelLevel);
                pstmt.setString(5, problems);
                pstmt.setBoolean(6, damageFound);
                pstmt.setDate(7, Date.valueOf(LocalDate.now()));
                pstmt.setString(8, photoNameToSave);
                pstmt.executeUpdate();

                if ("Before".equalsIgnoreCase(type)) {
                    PreparedStatement updStmt = conn.prepareStatement("UPDATE Booking SET status = 'Inspected Before' WHERE bookingID = ?");
                    updStmt.setInt(1, bookingId);
                    updStmt.executeUpdate();
                } else if ("After".equalsIgnoreCase(type)) {
                    String newStatus = damageFound ? "Completed - Damage Found" : "Completed - No Damage";
                    PreparedStatement updStmt = conn.prepareStatement("UPDATE Booking SET status = ? WHERE bookingID = ?");
                    updStmt.setString(1, newStatus);
                    updStmt.setInt(2, bookingId);
                    updStmt.executeUpdate();

                    if (!damageFound) {
                        int vehicleId = 0;
                        PreparedStatement vStmt = conn.prepareStatement("SELECT vehicleID FROM Booking WHERE bookingID = ?");
                        vStmt.setInt(1, bookingId);
                        java.sql.ResultSet vRs = vStmt.executeQuery();
                        if (vRs.next()) vehicleId = vRs.getInt("vehicleID");
                        if (vehicleId > 0) {
                            PreparedStatement freeV = conn.prepareStatement("UPDATE Vehicle SET maintenanceStatus = 'Available' WHERE vehicleID = ?");
                            freeV.setInt(1, vehicleId);
                            freeV.executeUpdate();
                        }
                    }
                }
            }
            String staffName = (String) request.getSession().getAttribute("staffName");
            ActivityLogUtil.log(staffName, "Submitted " + type + " inspection for booking ID: " + bookingId + (damageFound ? " (Damage Found)" : " (No Damage)"));
        } catch (Exception e) { e.printStackTrace(); }
        response.sendRedirect("BookingListServlet");
    }
}