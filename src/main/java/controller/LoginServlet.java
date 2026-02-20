package controller;

import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;
import java.sql.*;
import util.DBConnection;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String regNo = request.getParameter("reg_no");
        String password = request.getParameter("password");

        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT name FROM users WHERE reg_no=? AND password=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, regNo);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String name = rs.getString("name");

                // ✅ Set session attributes (optional)
                HttpSession session = request.getSession();
                session.setAttribute("user", regNo);
                session.setAttribute("name", name);

                // ✅ Send name to browser via script for sessionStorage
                response.setContentType("text/html");
                PrintWriter out = response.getWriter();
                out.println("<script>");
                out.println("sessionStorage.setItem('username', '" + name.replace("'", "\\'") + "');");
                out.println("window.location.href='userHome.html';");
                out.println("</script>");
            } else {
                PrintWriter out = response.getWriter();
                out.println("<script>alert('Invalid credentials!');window.location='login.html';</script>");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            PrintWriter out = response.getWriter();
            out.println("<script>alert('Database Error!');window.location='login.html';</script>");
        }
    }
}
