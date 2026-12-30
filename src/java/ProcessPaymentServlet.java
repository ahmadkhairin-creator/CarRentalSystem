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

@WebServlet(name = "ProcessPaymentServlet", urlPatterns = {"/ProcessPaymentServlet"})
@MultipartConfig
public class ProcessPaymentServlet extends HttpServlet {

    String dbURL = "jdbc:derby://localhost:1527/CarRentalDB";
    String dbUser = "owner";
    String dbPassword = "owner";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int bookingId = Integer.parseInt(request.getParameter("bookingId"));
        String paymentType = request.getParameter("paymentType");
        double amount = Double.parseDouble(request.getParameter("amount"));
        String paymentMethod = request.getParameter("paymentMethod");

        Part filePart = request.getPart("receiptImage");
        String fileName = filePart.getSubmittedFileName();
        if (fileName != null) {
            fileName = fileName.replace(" ", "_");
        }

        String receiptNameToSave = "";
        if (fileName != null && !fileName.isEmpty()) {
            // Save to the project's web/receipts folder
            String buildPath = getServletContext().getRealPath("");
            String projectPath = buildPath.replace("build" + File.separator + "web", "web");
            String uploadPath = projectPath + File.separator + "receipts";

            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) uploadDir.mkdir();

            try (InputStream inputStream = filePart.getInputStream();
                 FileOutputStream outputStream = new FileOutputStream(uploadPath + File.separator + fileName)) {
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            receiptNameToSave = fileName;
        }

        try {
            Class.forName("org.apache.derby.jdbc.ClientDriver");
            try (Connection conn = DriverManager.getConnection(dbURL, dbUser, dbPassword)) {

                String paySql = "INSERT INTO Payment (bookingID, amount, paymentMethod, paymentType, status, paymentDate, receiptName) " +
                                "VALUES (?, ?, ?, ?, ?, ?, ?)";
                PreparedStatement payStmt = conn.prepareStatement(paySql);
                payStmt.setInt(1, bookingId);
                payStmt.setDouble(2, amount);
                payStmt.setString(3, paymentMethod);
                payStmt.setString(4, paymentType);
                payStmt.setString(5, "Refund".equals(paymentType) ? "Refunded" : "Pending Verification");
                payStmt.setDate(6, Date.valueOf(LocalDate.now()));
                payStmt.setString(7, receiptNameToSave);
                payStmt.executeUpdate();

                // Update booking status
                if ("Deposit".equals(paymentType)) {
                    String updSql = "UPDATE Booking SET depositPaid = TRUE, status = ? WHERE bookingID = ?";
                    PreparedStatement updStmt = conn.prepareStatement(updSql);
                    updStmt.setString(1, "Confirmed");
                    updStmt.setInt(2, bookingId);
                    updStmt.executeUpdate();
                } else if ("Final".equals(paymentType)) {
                    String updSql = "UPDATE Booking SET status = ? WHERE bookingID = ?";
                    PreparedStatement updStmt = conn.prepareStatement(updSql);
                    updStmt.setString(1, "Completed");
                    updStmt.setInt(2, bookingId);
                    updStmt.executeUpdate();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        response.sendRedirect("MyBookingsServlet");
    }
}