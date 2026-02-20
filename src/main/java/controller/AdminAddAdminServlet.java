package controller;

import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;
import java.sql.*;
import util.DBConnection;

@WebServlet("/AdminAddAdminServlet")
public class AdminAddAdminServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("admin") == null) {
            res.sendRedirect("adminLogin.html");
            return;
        }
        String username = req.getParameter("username");
        String password = req.getParameter("password");

        if (username == null || password == null || username.trim().isEmpty() || password.trim().isEmpty()) {
            res.setContentType("text/html");
            PrintWriter out = res.getWriter();
            out.println("<script>alert('All fields must be filled!');history.back();</script>");
            return;
        }

        username = username.trim();
        password = password.trim();

        try (Connection con = DBConnection.getConnection()) {
            // Check for existing admin
            PreparedStatement checkStmt = con.prepareStatement("SELECT * FROM admin WHERE username = ?");
            checkStmt.setString(1, username);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next()) {
                res.setContentType("text/html");
                PrintWriter out = res.getWriter();
                out.println("<script>alert('Admin username already exists!');history.back();</script>");
                return;
            }
            // Insert into correct table
            PreparedStatement ps = con.prepareStatement("INSERT INTO admin (username, password) VALUES (?, ?)");
            ps.setString(1, username);
            ps.setString(2, password);
            ps.executeUpdate();

            res.setContentType("text/html");
            PrintWriter out = res.getWriter();
            out.println("<script>alert('New admin added successfully!');window.location='adminHome.html';</script>");
        } catch (SQLException e) {
            e.printStackTrace();
            res.setContentType("text/html");
            PrintWriter out = res.getWriter();
            out.println("<script>alert('Error adding admin: " + e.getMessage() + "');history.back();</script>");
        }
    }
}
