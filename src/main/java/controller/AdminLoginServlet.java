package controller;



import jakarta.servlet.http.*;

import jakarta.servlet.annotation.WebServlet;

import java.io.*;

import java.sql.*;

import util.DBConnection;



@WebServlet("/AdminLoginServlet")

public class AdminLoginServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {

        String username = req.getParameter("username");

        String password = req.getParameter("password");

        

        try (Connection con = DBConnection.getConnection()) {

            String sql = "SELECT * FROM admin WHERE username=? AND password=?";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, username);

            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            

            if (rs.next()) {

                HttpSession session = req.getSession();

                session.setAttribute("admin", username);

                res.sendRedirect("adminHome.html");

            } else {

                res.setContentType("text/html");

                PrintWriter out = res.getWriter();

                out.println("<script>alert('Invalid admin credentials!');window.location='adminLogin.html';</script>");

            }

        } catch (SQLException e) {

            e.printStackTrace();

        }

    }

}