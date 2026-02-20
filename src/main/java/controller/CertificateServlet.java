package controller;

import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import util.DBConnection;

@WebServlet("/CertificateServlet")
public class CertificateServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            res.sendRedirect("login.html");
            return;
        }
        
        String regNo = (String) session.getAttribute("user");
        String name = (String) session.getAttribute("name");
        String eventId = req.getParameter("event_id");
        
        try (Connection con = DBConnection.getConnection()) {
            // Check if registered
            String checkSql = "SELECT * FROM participants WHERE reg_no=? AND event_id=?";
            PreparedStatement ps1 = con.prepareStatement(checkSql);
            ps1.setString(1, regNo);
            ps1.setString(2, eventId);
            ResultSet rs1 = ps1.executeQuery();
            
            if (!rs1.next()) {
                res.setContentType("text/html");
                PrintWriter out = res.getWriter();
                out.println("<script>alert('You are not registered for this event!');history.back();</script>");
                return;
            }
            
            // Get event details
            String eventSql = "SELECT event_name, event_date FROM events WHERE event_id=?";
            PreparedStatement ps2 = con.prepareStatement(eventSql);
            ps2.setString(1, eventId);
            ResultSet rs2 = ps2.executeQuery();
            
            if (rs2.next()) {
                String eventName = rs2.getString("event_name");
                String eventDate = rs2.getString("event_date");
                
                // Check if event date has passed
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                LocalDate eventLocalDate = LocalDate.parse(eventDate, formatter);
                LocalDate today = LocalDate.now();
                
                if (eventLocalDate.isAfter(today)) {
                    res.setContentType("text/html");
                    PrintWriter out = res.getWriter();
                    out.println("<!DOCTYPE html>");
                    out.println("<html><head><title>Certificate Not Available</title>");
                    out.println("<style>");
                    out.println("body { font-family: Arial, sans-serif; background: #f5f5f5; display: flex; justify-content: center; align-items: center; height: 100vh; margin: 0; }");
                    out.println(".message-box { background: white; padding: 40px; border-radius: 10px; box-shadow: 0 4px 6px rgba(0,0,0,0.1); text-align: center; max-width: 500px; }");
                    out.println(".icon { font-size: 60px; margin-bottom: 20px; }");
                    out.println("h1 { color: #8B0000; margin-bottom: 15px; }");
                    out.println("p { color: #666; line-height: 1.6; margin-bottom: 25px; }");
                    out.println(".btn { padding: 12px 30px; background: #8B0000; color: white; border: none; border-radius: 5px; cursor: pointer; text-decoration: none; display: inline-block; }");
                    out.println(".btn:hover { background: #6B0000; }");
                    out.println("</style></head><body>");
                    
                    out.println("<div class='message-box'>");
                    out.println("<div class='icon'>📅</div>");
                    out.println("<h1>Certificate Not Available Yet</h1>");
                    out.println("<p>The event <strong>\"" + eventName + "\"</strong> is scheduled for <strong>" + eventDate + "</strong>.</p>");
                    out.println("<p>Certificates can only be downloaded after the event has been completed.</p>");
                    out.println("<p>Please check back after <strong>" + eventDate + "</strong>.</p>");
                    out.println("<a href='javascript:history.back()' class='btn'>⬅ Go Back</a>");
                    out.println("</div>");
                    
                    out.println("</body></html>");
                    return;
                }
                
                // Event has passed, generate certificate
                res.setContentType("text/html");
                PrintWriter out = res.getWriter();
                
                out.println("<!DOCTYPE html>");
                out.println("<html><head><title>Certificate of Participation</title>");
                out.println("<meta charset='UTF-8'>");
                out.println("<style>");
                out.println("@media print { body { background: white; } .no-print { display: none; } .certificate { box-shadow: none; width: 99%; margin: 6px 0; padding: 16px !important; } }");
                out.println("body { font-family: 'Georgia', serif; margin: 0; padding: 0; background: #f5f5f5; }");
                out.println(".certificate { width: 790px; margin: 10px auto; padding: 28px;");
                out.println("  border: 12px solid #8B0000; background: white; text-align: center;");
                out.println("  box-shadow: 0 0 14px rgba(0,0,0,0.14); }");
                out.println(".logo-container { text-align: center; margin-bottom: 17px; }");
                out.println(".logo { width: 87px; height: 87px; object-fit: contain; }");
                out.println(".border-inner { border: 2px solid #FFD700; padding: 17px; }");
                out.println("h1 { font-size: 32px; color: #8B0000; margin: 12px 0; letter-spacing: 2px; }");
                out.println("h2 { font-size: 16px; margin: 13px 0; color: #333; }");
                out.println("p { font-size: 14px; line-height: 1.7; color: #444; margin: 9px 0; }");
                out.println(".name { font-size: 23px; font-weight: bold; color: #8B0000; margin: 18px 0;");
                out.println("  text-transform: uppercase; letter-spacing: 0.8px; }");
                out.println(".event { font-size: 18px; font-style: italic; color: #0066cc; margin: 14px 0; font-weight: 600; }");
                out.println(".regno { font-size: 13px; color: #666; margin: 8px 0; }");
                out.println(".footer { margin-top: 24px; padding-top: 10px; border-top: 2px solid #FFD700; }");
                out.println(".university { font-size: 15px; font-weight: bold; color: #8B0000; margin: 4px 0; }");
                out.println(".tagline { font-size: 11px; color: #c44569; font-style: italic; margin: 3px 0; }");
                out.println("</style></head><body>");
                
                out.println("<div class='certificate'>");
                out.println("<div class='border-inner'>");
                
                // Logo at top center
                out.println("<div class='logo-container'>");
                out.println("<img src='" + req.getContextPath() + "/images/Cutmlogo.png' alt='CUTM Logo' class='logo'>");
                out.println("</div>");
                
                out.println("<h1>🏆 CERTIFICATE OF PARTICIPATION 🏆</h1>");
                out.println("<hr style='width: 70%; border: 2px solid #FFD700; margin: 12px auto;'>");
                
                out.println("<h2>This is to certify that</h2>");
                out.println("<p class='name'>" + name + "</p>");
                out.println("<p class='regno'>Registration Number: <b>" + regNo + "</b></p>");
                
                out.println("<h2>has successfully participated in</h2>");
                out.println("<p class='event'>\"" + eventName + "\"</p>");
                out.println("<p style='font-size: 13px;'>Held on: <b>" + eventDate + "</b></p>");
                
                out.println("<div class='footer'>");
                out.println("<p class='university'>Centurion University of Technology and Management</p>");
                out.println("<p class='tagline'>Shaping Lives... Empowering Communities...</p>");
                out.println("<p style='font-size: 10px; color: #888; margin-top: 7px;'>Event Management Portal - CUTM</p>");
                out.println("</div>");
                
                out.println("</div></div>");
                
                out.println("<div style='text-align: center; margin: 14px;' class='no-print'>");
                out.println("<button onclick='window.print()' style='padding: 11px 26px; font-size: 14px; background: #8B0000; color: white; border: none; border-radius: 5px; cursor: pointer; margin: 4px;'>🖨 Print Certificate</button>");
                out.println("<button onclick='window.history.back()' style='padding: 11px 26px; font-size: 14px; background: #666; color: white; border: none; border-radius: 5px; cursor: pointer; margin: 4px;'>⬅ Back</button>");
                out.println("</div>");
                
                out.println("</body></html>");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            res.setContentType("text/html");
            PrintWriter out = res.getWriter();
            out.println("<script>alert('Error generating certificate!');history.back();</script>");
        }
    }
}