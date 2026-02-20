package controller;

import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;
import java.sql.*;
import util.DBConnection;

@WebServlet("/UserRegisterEventServlet")
public class UserRegisterEventServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            res.sendRedirect("login.html");
            return;
        }
        String regNo = (String) session.getAttribute("user");
        String eventId = req.getParameter("event_id");
        
        try (Connection con = DBConnection.getConnection()) {
            // Check if already registered
            String checkSql = "SELECT * FROM participants WHERE reg_no=? AND event_id=?";
            PreparedStatement checkPs = con.prepareStatement(checkSql);
            checkPs.setString(1, regNo);
            checkPs.setString(2, eventId);
            ResultSet rs = checkPs.executeQuery();
            
            if (rs.next()) {
                res.setContentType("text/html");
                PrintWriter out = res.getWriter();
                out.println("<script>alert('You are already registered for this event!');window.location='EventListServlet'</script>");
                return;
            }
            
            // Register for event
            String sql = "INSERT INTO participants (reg_no, event_id) VALUES (?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, regNo);
            ps.setString(2, eventId);
            ps.executeUpdate();
            
            res.setContentType("text/html");
            PrintWriter out = res.getWriter();
            out.println("<script>alert('Registered for event successfully!');window.location='EventListServlet'</script>");
        } catch (SQLException e) {
            e.printStackTrace();
            res.setContentType("text/html");
            PrintWriter out = res.getWriter();
            out.println("<script>alert('Registration failed!');history.back();</script>");
        }
    }
}
