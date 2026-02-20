package controller;

import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;
import java.sql.*;
import util.DBConnection;

@WebServlet("/AdminChangePasswordServlet")
public class AdminChangePasswordServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("admin") == null) {
            res.sendRedirect("adminLogin.html");
            return;
        }
        String username = (String) session.getAttribute("admin");
        String oldPassword = req.getParameter("oldPassword");
        String newPassword = req.getParameter("newPassword");
        
        try (Connection con = DBConnection.getConnection()) {
            String checkSql = "SELECT * FROM admin WHERE username=? AND password=?";
            PreparedStatement ps1 = con.prepareStatement(checkSql);
            ps1.setString(1, username);
            ps1.setString(2, oldPassword);
            ResultSet rs = ps1.executeQuery();
            
            if (rs.next()) {
                String updateSql = "UPDATE admin SET password=? WHERE username=?";
                PreparedStatement ps2 = con.prepareStatement(updateSql);
                ps2.setString(1, newPassword);
                ps2.setString(2, username);
                ps2.executeUpdate();
                
                res.setContentType("text/html");
                PrintWriter out = res.getWriter();
                out.println("<script>alert('Password changed successfully!');window.location='adminHome.html'</script>");
            } else {
                res.setContentType("text/html");
                PrintWriter out = res.getWriter();
                out.println("<script>alert('Old password incorrect!');history.back();</script>");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
