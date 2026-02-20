package controller;

import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;
import java.sql.*;
import util.DBConnection;

@WebServlet("/AdminRegisterStudentServlet")
public class AdminRegisterStudentServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("admin") == null) {
            res.sendRedirect("adminLogin.html");
            return;
        }

        res.setContentType("text/html");
        PrintWriter out = res.getWriter();

        String regNo = req.getParameter("reg_no");
        String eventId = req.getParameter("event_id");

        // ✅ Validate input
        if (regNo == null || eventId == null || regNo.trim().isEmpty() || eventId.trim().isEmpty()) {
            out.println("<script>alert('All fields must be filled!');history.back();</script>");
            return;
        }

        regNo = regNo.trim();
        eventId = eventId.trim();

        try (Connection con = DBConnection.getConnection()) {
            // ✅ Check if user exists
            String checkUser = "SELECT * FROM users WHERE TRIM(reg_no)=?";
            PreparedStatement ps1 = con.prepareStatement(checkUser);
            ps1.setString(1, regNo);
            ResultSet rs1 = ps1.executeQuery();
            if (!rs1.next()) {
                out.println("<script>alert('User not found!');history.back();</script>");
                return;
            }

            // ✅ Check if event exists
            String checkEvent = "SELECT * FROM events WHERE event_id=?";
            PreparedStatement ps2 = con.prepareStatement(checkEvent);
            ps2.setString(1, eventId);
            ResultSet rs2 = ps2.executeQuery();
            if (!rs2.next()) {
                out.println("<script>alert('Event not found!');history.back();</script>");
                return;
            }

            // ✅ Check if already registered
            String checkReg = "SELECT * FROM participants WHERE reg_no=? AND event_id=?";
            PreparedStatement ps3 = con.prepareStatement(checkReg);
            ps3.setString(1, regNo);
            ps3.setString(2, eventId);
            ResultSet rs3 = ps3.executeQuery();
            if (rs3.next()) {
                out.println("<script>alert('Student is already registered for this event!');history.back();</script>");
                return;
            }

            // ✅ Register student
            String sql = "INSERT INTO participants (reg_no, event_id) VALUES (?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, regNo);
            ps.setString(2, eventId);
            ps.executeUpdate();

            out.println("<script>alert('Student registered successfully!');window.location='adminHome.html';</script>");
        } catch (SQLException e) {
            e.printStackTrace();
            out.println("<script>alert('Registration failed!');history.back();</script>");
        }
    }

    // ✅ Optional: Handle GET requests gracefully
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("text/html");
        PrintWriter out = res.getWriter();
        out.println("<script>alert('Access denied! Please use the form to submit data.');window.location='adminRegisterStudent.html';</script>");
    }
}
