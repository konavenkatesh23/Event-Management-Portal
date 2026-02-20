package controller;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;
import java.sql.*;
import util.DBConnection;

@WebServlet("/EventAddServlet")
public class EventAddServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        String eventName = req.getParameter("eventName");
        String category = req.getParameter("category");
        String eventDate = req.getParameter("eventDate");
        String mode = req.getParameter("mode");
        String department = req.getParameter("department");
        // description is optional, add if you want to save it in DB
        // String eventDescription = req.getParameter("eventDescription");

        try (Connection con = DBConnection.getConnection()) {
            // The 'approved' column will default to FALSE
            String sql = "INSERT INTO events (event_name, category, event_date, mode, department) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, eventName);
            ps.setString(2, category);
            ps.setString(3, eventDate);
            ps.setString(4, mode);
            ps.setString(5, department);

            int result = ps.executeUpdate();

            res.setContentType("text/html");
            PrintWriter out = res.getWriter();

            if (result > 0) {
                out.println("<script>alert('Event added successfully!'); window.location='adminHome.html';</script>");
            } else {
                out.println("<script>alert('Failed to add event!'); history.back();</script>");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            res.setContentType("text/html");
            PrintWriter out = res.getWriter();
            out.println("<script>alert('Database error!'); history.back();</script>");
        }
    }
}
