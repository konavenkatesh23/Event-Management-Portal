package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.sql.*;
import util.DBConnection;

@WebServlet("/AdminViewEventsServlet")
public class AdminViewEventsServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String category = req.getParameter("category");
        res.setContentType("text/html");
        PrintWriter out = res.getWriter();

        out.println("<html><head><title>Events By Category</title>");
        out.println("<style>");
        out.println("body {font-family:Arial,sans-serif;background:#f6f8fa;margin:0;padding:24px;}");
        out.println("table {border-collapse: collapse;width: 80%;margin:32px auto;background:#fff;box-shadow:0 2px 24px #d3d9e3;}");
        out.println("th, td {border:1px solid #dee2e6;padding:12px;text-align:center;}");
        out.println("th {background:#f093fb;color:#333;}");
        out.println("h2 {color:#f5576c;text-align:center;}");
        out.println(".backlink {display: block; width: 120px; margin: 0 auto 24px auto; text-align: center; background: #f093fb; color: #fff; padding: 9px 0; border-radius: 5px; text-decoration: none;}");
        out.println("</style>");
        out.println("</head><body>");
        out.println("<a class='backlink' href='adminViewEvents.html'>⬅ Back</a>");
        out.println("<h2>Events in Category: " + (category == null ? "All" : category) + "</h2>");

        if (category == null || category.trim().isEmpty()) {
            out.println("<p style='text-align:center;color:#e74c3c;'>No category selected.</p>");
            out.println("</body></html>");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            String sql;
            if ("Others".equalsIgnoreCase(category)) {
                sql = "SELECT event_id, event_name, event_date, category FROM events WHERE category NOT IN ('Technical','Cultural','Sports')";
            } else {
                sql = "SELECT event_id, event_name, event_date, category FROM events WHERE category=?";
            }
            PreparedStatement ps = con.prepareStatement(sql);
            if (!"Others".equalsIgnoreCase(category)) {
                ps.setString(1, category);
            }
            ResultSet rs = ps.executeQuery();

            out.println("<table>");
            out.println("<tr><th>Event ID</th><th>Event Name</th><th>Date</th><th>Category</th></tr>");
            boolean found = false;
            while (rs.next()) {
                found = true;
                out.println("<tr>");
                out.println("<td>" + rs.getString("event_id") + "</td>");
                out.println("<td>" + rs.getString("event_name") + "</td>");
                out.println("<td>" + rs.getString("event_date") + "</td>");
                out.println("<td>" + rs.getString("category") + "</td>");
                out.println("</tr>");
            }
            if (!found) {
                out.println("<tr><td colspan='4'>No events found in this category.</td></tr>");
            }
            out.println("</table>");
        } catch (Exception e) {
            out.println("<p style='color:#e74c3c;text-align:center;'>Error: " + e.getMessage() + "</p>");
        }

        out.println("</body></html>");
    }
}
