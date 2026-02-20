package controller;

import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;
import java.sql.*;
import util.DBConnection;

@WebServlet("/UserViewRegisteredEventsServlet")
public class UserViewRegisteredEventsServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login.html");
            return;
        }
        
        String regNo = (String) session.getAttribute("user");
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'><head><meta charset='UTF-8'><title>My Registered Events</title>");
        out.println("<style>");
        out.println("body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background: #f6f6fa; padding: 30px; }");
        out.println(".main-box { background: #fff; border-radius: 18px; padding: 34px 26px 22px 26px; box-shadow: 0 6px 32px rgba(118, 75, 162, 0.12); max-width: 900px; margin: 0 auto; }");
        out.println(".page-title { font-size: 2.1rem; color: #5e35b1; font-weight: 700; margin-bottom: 20px; text-align:center; letter-spacing: 1px; }");
        out.println(".styled-table { border-collapse: collapse; margin: 0 auto 18px auto; font-size: 16px; min-width: 860px; border-radius: 14px 14px 0 0; overflow: hidden; box-shadow: 0 0 14px rgba(102, 126, 234, 0.08); background: white; }");
        out.println(".styled-table thead tr { background: linear-gradient(91deg, #667eea 0%, #764ba2 100%); color: #fff; text-align: left; }");
        out.println(".styled-table th, .styled-table td { padding: 12px 18px; }");
        out.println(".styled-table tbody tr { border-bottom: 1px solid #e1e1e1; background: #fff; }");
        out.println(".styled-table tbody tr:nth-of-type(even) { background: #f5f4fa; }");
        out.println(".styled-table tbody tr:last-of-type { border-bottom: 2px solid #764ba2; }");
        out.println(".cert-link { color: #5646e2; font-weight:600; text-decoration: none; transition: color 0.20s; }");
        out.println(".cert-link:hover { color: #2d1582; text-decoration: underline; }");
        out.println(".back-link { color: #7c4dff; text-decoration: none; font-size: 16px; margin-top: 13px; display:inline-block; }");
        out.println(".back-link:hover { text-decoration: underline; color: #4b3b84; }");
        out.println("</style></head><body>");
        out.println("<div class='main-box'>");
        out.println("<h1 class='page-title'>My Registered Events</h1>");
        out.println("<table class='styled-table'><thead><tr>");
        out.println("<th>Event ID</th>");
        out.println("<th>Event Name</th>");
        out.println("<th>Category</th>");
        out.println("<th>Date</th>");
        out.println("<th>Mode</th>");
        out.println("<th>Department</th>");
        out.println("<th>Certificate</th>");
        out.println("</tr></thead><tbody>");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                "SELECT e.event_id, e.event_name, e.category, e.event_date, e.mode, e.department FROM events e "
                    + "JOIN participants p ON e.event_id = p.event_id WHERE p.reg_no = ?")) {
            ps.setString(1, regNo);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                out.println("<tr>");
                out.println("<td>" + rs.getInt("event_id") + "</td>");
                out.println("<td>" + rs.getString("event_name") + "</td>");
                out.println("<td>" + rs.getString("category") + "</td>");
                out.println("<td>" + rs.getString("event_date") + "</td>");
                out.println("<td>" + rs.getString("mode") + "</td>");
                out.println("<td>" + rs.getString("department") + "</td>");
                out.println("<td><a href='CertificateServlet?event_id=" + rs.getInt("event_id") + "' class='cert-link'>Download</a></td>");
                out.println("</tr>");
            }
        } catch (SQLException e) {
            out.println("<tr><td colspan='7'>Database error: " + e.getMessage() + "</td></tr>");
        }

        out.println("</tbody></table>");
        out.println("<a href='userHome.html' class='back-link'>&larr; Back to Home</a>");
        out.println("</div></body></html>");
    }
}
