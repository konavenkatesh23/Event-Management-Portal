package controller;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;
import java.sql.*;
import util.DBConnection;

@WebServlet("/ViewStudentsServlet")
public class ViewStudentsServlet extends HttpServlet {
private static final long serialVersionUID = 1L;
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try (Connection con = DBConnection.getConnection()) {
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT reg_no, name FROM users");

            res.setContentType("text/html");
            PrintWriter out = res.getWriter();

            out.println("<!DOCTYPE html><html><head><title>All Students</title>");
            out.println("<link href='https://fonts.googleapis.com/css2?family=Montserrat:wght@400;700&display=swap' rel='stylesheet'>");
            out.println("<style>");
            out.println("body {background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); font-family: 'Montserrat', Arial, sans-serif; margin:0; padding:0;}");
            out.println(".container { max-width:900px; margin:84px auto 0 auto; padding:44px 32px; background:white; border-radius:20px; box-shadow: 0 14px 48px rgba(200,50,150,0.08); }");
            out.println("h2 {color:#f5576c; font-size:29px; font-weight:700; margin-bottom:28px; text-align:center;}");
            out.println("table { width:100%; border-radius: 10px; background: #faf5ff; box-shadow: 0 10px 32px rgba(210,70,180,0.07); overflow:hidden; margin-top:16px;}");
            out.println("th, td { padding:14px 19px; text-align:center; font-size:17px; border: none; }");
            out.println("th { background:#f5576c; color:#fff; }");
            out.println("tr:nth-child(even) {background:#fcedfc;}");
            out.println("tr:hover {background:#ffeef8;}");
            out.println("a { color:#764ba2; text-decoration:none; font-weight:600; transition:.2s; }");
            out.println("a:hover { color:#f5576c; text-decoration:underline; }");
            out.println(".btn { display:inline-block; padding:11px 24px; border-radius:7px; background:linear-gradient(135deg,#f093fb,#f5576c); color:#fff; font-weight:600; text-decoration:none; margin-top:36px; letter-spacing:0.5px; }");
            out.println("</style>");
            out.println("</head><body>");
            out.println("<div class='container'>");
            out.println("<h2>Student Records</h2>");
            out.println("<table><tr><th>Registration No.</th><th>Name</th></tr>");

            while(rs.next()){
                String regNo = rs.getString("reg_no");
                String name = rs.getString("name");
                out.print("<tr><td>" + regNo + "</td>");
                out.print("<td><a href='ViewStudentDetailsServlet?reg_no=" + regNo + "'>" + name + "</a></td></tr>");
            }

            out.print("</table>");
            out.println("<a class='btn' href='adminHome.html'>Back to Admin Home</a>");
            out.println("</div></body></html>");
        } catch(Exception e) {
            throw new ServletException(e);
        }
    }
}
