package controller;

import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;
import java.sql.*;

@WebServlet("/RegisterServlet")
public class RegisterServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String regNo = req.getParameter("reg_no");
        String name = req.getParameter("name");
        String password = req.getParameter("password");

        try (Connection con = util.DBConnection.getConnection()) {
            // Check if reg_no already exists
            PreparedStatement checkPs = con.prepareStatement("SELECT reg_no FROM users WHERE reg_no = ?");
            checkPs.setString(1, regNo);
            ResultSet rs = checkPs.executeQuery();
            if (rs.next()) {
                // Already registered
                res.setContentType("text/html");
                PrintWriter out = res.getWriter();
                out.print("<script>alert('Registration number already exists!');window.location='register.html';</script>");
                return;
            }

            // Insert new user
            PreparedStatement ps = con.prepareStatement("INSERT INTO users (reg_no, name, password) VALUES (?, ?, ?)");
            ps.setString(1, regNo);
            ps.setString(2, name);
            ps.setString(3, password);
            int status = ps.executeUpdate();

            if (status > 0) {
                res.setContentType("text/html");
                PrintWriter out = res.getWriter();
                out.print("<script>alert('Registration successful! You can now login.');window.location='login.html';</script>");
            } else {
                res.setContentType("text/html");
                PrintWriter out = res.getWriter();
                out.print("<script>alert('Registration failed. Please try again.');window.location='register.html';</script>");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            res.setContentType("text/html");
            PrintWriter out = res.getWriter();
            out.print("<script>alert('Registration error!');window.location='register.html';</script>");
        }
    }
}
