package controller;

import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;
import java.sql.*;
import util.DBConnection;

@WebServlet("/EventDeleteServlet")
public class EventDeleteServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("admin") == null) {
            res.sendRedirect("adminLogin.html");
            return;
        }
        
        String eventId = req.getParameter("event_id");
        
        try (Connection con = DBConnection.getConnection()) {
            // First delete all participants registered for this event
            String deletePart = "DELETE FROM participants WHERE event_id=?";
            PreparedStatement ps1 = con.prepareStatement(deletePart);
            ps1.setString(1, eventId);
            ps1.executeUpdate();
            
            // Then delete the event
            String deleteEvent = "DELETE FROM events WHERE event_id=?";
            PreparedStatement ps2 = con.prepareStatement(deleteEvent);
            ps2.setString(1, eventId);
            ps2.executeUpdate();
            
            res.setContentType("text/html");
            PrintWriter out = res.getWriter();
            out.println("<script>alert('Event deleted successfully!');window.location='EventListServlet'</script>");
        } catch (SQLException e) {
            e.printStackTrace();
            res.setContentType("text/html");
            PrintWriter out = res.getWriter();
            out.println("<script>alert('Error deleting event!');history.back();</script>");
        }
    }
}
