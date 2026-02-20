package controller;

import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;
import java.sql.*;
import util.DBConnection;

@WebServlet("/UserChangePasswordServlet")
public class UserChangePasswordServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            res.sendRedirect("login.html");
            return;
        }
        String regNo = (String) session.getAttribute("user");
        String oldPassword = req.getParameter("oldPassword");
        String newPassword = req.getParameter("newPassword");
        
        try (Connection con = DBConnection.getConnection()) {
            String checkSql = "SELECT * FROM users WHERE reg_no=? AND password=?";
            PreparedStatement ps1 = con.prepareStatement(checkSql);
            ps1.setString(1, regNo);
            ps1.setString(2, oldPassword);
            ResultSet rs = ps1.executeQuery();
            
            if (rs.next()) {
                String updateSql = "UPDATE users SET password=? WHERE reg_no=?";
                PreparedStatement ps2 = con.prepareStatement(updateSql);
                ps2.setString(1, newPassword);
                ps2.setString(2, regNo);
                ps2.executeUpdate();
                
                res.setContentType("text/html");
                PrintWriter out = res.getWriter();
                out.println("<script>alert('Password changed successfully!');window.location='userHome.html'</script>");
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
