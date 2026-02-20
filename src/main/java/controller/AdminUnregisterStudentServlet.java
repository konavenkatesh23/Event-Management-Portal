package controller;

import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;
import java.sql.*;
import util.DBConnection;

@WebServlet("/AdminUnregisterStudentServlet")
public class AdminUnregisterStudentServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("admin") == null) {
            res.sendRedirect("adminLogin.html");
            return;
        }

        // ✅ Parameter names updated to match HTML
        String regNo = req.getParameter("reg_no");
        String eventId = req.getParameter("event_id");

        res.setContentType("text/html");
        PrintWriter out = res.getWriter();

        if (regNo == null || eventId == null || regNo.trim().isEmpty() || eventId.trim().isEmpty()) {
            out.println("<script>alert('Please fill in all fields!');history.back();</script>");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            String sql = "DELETE FROM participants WHERE reg_no = ? AND event_id = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, regNo);
            ps.setString(2, eventId);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                out.println("<script>alert('✅ Student unregistered successfully!');window.location='adminHome.html';</script>");
            } else {
                out.println("<script>alert('❌ Registration not found!');history.back();</script>");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            out.println("<script>alert('⚠️ Error while unregistering student! Please try again.');history.back();</script>");
        }
    }
}
