package controller;

import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;
import java.sql.*;
import util.DBConnection;

@WebServlet("/EventListServlet")
public class EventListServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);

        // Check if user is logged in
        if (session == null) {
            response.sendRedirect("login.html");
            return;
        }

        // Determine if user is admin or student
        boolean isAdmin = (session.getAttribute("admin") != null);
        String backLink = isAdmin ? "adminHome.html" : "userHome.html";
        String backText = isAdmin ? "Admin Home" : "Student Home";
        String pageContext = isAdmin ? "Admin" : "Student";

        // Get category filter parameter (for student filter)
        String selectedCategory = request.getParameter("category");
        if (selectedCategory == null || selectedCategory.equals("All") || selectedCategory.trim().isEmpty()) {
            selectedCategory = "All";
        }

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'><head><meta charset='UTF-8'><title>Available Events - " + pageContext + "</title>");
        out.println("<style>");
        out.println("body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background: #f5f5f5; padding: 26px; }");
        out.println(".main-box { background: #fff; border-radius: 20px; padding: 32px 32px 22px 32px; box-shadow: 0 6px 40px rgba(102, 126, 234, 0.10); max-width: 940px; margin: 0 auto; }");
        out.println(".styled-table { border-collapse: collapse; margin: 10px 0 22px 0; font-size: 17px; min-width: 860px; border-radius: 15px 15px 0 0; overflow: hidden; box-shadow: 0 0 16px rgba(94, 53, 177, 0.11); background: white; }");
        out.println(".styled-table thead tr { background: linear-gradient(90deg, #667eea 0%, #764ba2 100%); color: #fff; text-align: left; }");
        out.println(".styled-table th, .styled-table td { padding: 14px 22px; }");
        out.println(".styled-table tbody tr { border-bottom: 1px solid #f3f3f3; background: #fff; }");
        out.println(".styled-table tbody tr:nth-of-type(even) { background: #f3f3f3; }");
        out.println(".styled-table tbody tr:last-of-type { border-bottom: 2px solid #764ba2; }");
        out.println(".delete-btn { padding: 8px 18px; border: none; border-radius: 7px; color: #fff; font-weight: 600; font-size: 14px; background: #e53935; cursor: pointer; transition: background 0.2s; }");
        out.println(".delete-btn:hover { background: #a31616; }");
        out.println(".register-btn { padding: 8px 18px; border: none; border-radius: 7px; color: #fff; font-weight: 600; font-size: 14px; background: #43a047; cursor: pointer; transition: background 0.2s; }");
        out.println(".register-btn:hover { background: #388e3c; }");
        out.println(".page-title { font-size: 2.2rem; color: #3d246c; font-weight: 800; margin-bottom: 18px; text-align:center; }");
        out.println(".back-link { color: #7c4dff; text-decoration: none; font-size: 16px; margin-top: 12px; display:inline-block; }");
        out.println(".back-link:hover { text-decoration: underline; color: #4b3b84; }");
        out.println(".filter-form {margin-bottom:18px;text-align:center;}");
        out.println(".filter-form select {padding:7px 12px;border-radius:7px;font-size:16px;margin:0 6px;} ");
        out.println(".filter-form button {padding:7px 14px;border-radius:8px;background:#5533cc;color:#fff;font-weight:600;border:none;cursor:pointer;} ");
        out.println("</style></head><body>");
        out.println("<div class='main-box'>");
        out.println("<h1 class='page-title'>Available Events</h1>");

        // Category filter dropdown for users only
        if (!isAdmin) {
            out.println("<form method='get' action='EventListServlet' class='filter-form'>");
            out.println("<label for='category' style='font-weight:600;color:#5533cc;'>Choose Category:</label>");
            out.println("<select name='category' id='category'>");
            out.println("<option value='All'" + ("All".equals(selectedCategory) ? " selected" : "") + ">All</option>");
            out.println("<option value='Technical'" + ("Technical".equals(selectedCategory) ? " selected" : "") + ">Technical</option>");
            out.println("<option value='Cultural'" + ("Cultural".equals(selectedCategory) ? " selected" : "") + ">Cultural</option>");
            out.println("<option value='Sports'" + ("Sports".equals(selectedCategory) ? " selected" : "") + ">Sports</option>");
            out.println("<option value='Others'" + ("Others".equals(selectedCategory) ? " selected" : "") + ">Others</option>");
            out.println("</select>");
            out.println("<button type='submit'>Filter</button>");
            out.println("</form>");
        }

        out.println("<table class='styled-table'><thead><tr>");
        out.println("<th>Event ID</th>");
        out.println("<th>Event Name</th>");
        out.println("<th>Category</th>");
        out.println("<th>Date</th>");
        out.println("<th>Mode</th>");
        out.println("<th>Department</th>");

        // Show different action column based on user role
        if (isAdmin) {
            out.println("<th>Delete</th>");
        } else {
            out.println("<th>Register</th>");
        }
        out.println("</tr></thead><tbody>");

        String sql;
        PreparedStatement ps = null;
        try (Connection con = DBConnection.getConnection()) {
            if (!isAdmin && selectedCategory != null && !"All".equals(selectedCategory)) {
                if ("Others".equalsIgnoreCase(selectedCategory)) {
                    sql = "SELECT * FROM events WHERE category NOT IN ('Technical', 'Cultural', 'Sports')";
                    ps = con.prepareStatement(sql);
                } else {
                    sql = "SELECT * FROM events WHERE category = ?";
                    ps = con.prepareStatement(sql);
                    ps.setString(1, selectedCategory);
                }
            } else {
                sql = "SELECT * FROM events";
                ps = con.prepareStatement(sql);
            }
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                out.println("<tr>");
                out.println("<td>" + rs.getInt("event_id") + "</td>");
                out.println("<td>" + rs.getString("event_name") + "</td>");
                out.println("<td>" + rs.getString("category") + "</td>");
                out.println("<td>" + rs.getString("event_date") + "</td>");
                out.println("<td>" + rs.getString("mode") + "</td>");
                out.println("<td>" + rs.getString("department") + "</td>");

                // Show different buttons based on user role
                if (isAdmin) {
                    out.println("<td><form action='EventDeleteServlet' method='post' style='display:inline; margin:0;'>"
                        + "<input type='hidden' name='event_id' value='" + rs.getInt("event_id") + "' />"
                        + "<button type='submit' class='delete-btn'>Delete</button>"
                        + "</form></td>");
                } else {
                    out.println("<td><form action='UserRegisterEventServlet' method='post' style='display:inline; margin:0;'>"
                        + "<input type='hidden' name='event_id' value='" + rs.getInt("event_id") + "' />"
                        + "<button type='submit' class='register-btn'>Register</button>"
                        + "</form></td>");
                }

                out.println("</tr>");
            }
        } catch (SQLException e) {
            out.println("<tr><td colspan='7'>Database error: " + e.getMessage() + "</td></tr>");
        }

        out.println("</tbody></table>");
        out.println("<a href='" + backLink + "' class='back-link'>&larr; Back to " + backText + "</a>");
        out.println("</div></body></html>");
    }
}
