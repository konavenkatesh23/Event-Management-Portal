package controller;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;
import java.sql.*;
import util.DBConnection;

@WebServlet("/ViewEventRegistrationsServlet")
public class ViewEventRegistrationsServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try (Connection con = DBConnection.getConnection()) {
            // Get all events
            Statement eventSt = con.createStatement();
            ResultSet eventRs = eventSt.executeQuery("SELECT event_id, event_name FROM events");

            res.setContentType("text/html");
            PrintWriter out = res.getWriter();

            out.println("<!DOCTYPE html><html><head><title>Event Registrations</title>");
            out.println("<link href='https://fonts.googleapis.com/css2?family=Montserrat:wght@400;700&display=swap' rel='stylesheet'>");
            out.println("<style>");
            out.println("body{background:linear-gradient(135deg,#f093fb 0%,#f5576c 100%);font-family:'Montserrat',Arial,sans-serif;margin:0;}");
            out.println(".container{max-width:920px;margin:70px auto;padding:40px 34px;background:white;border-radius:24px;box-shadow:0 14px 40px rgba(210,50,150,0.10);}");
            out.println("h2{color:#f5576c;font-size:30px;margin-bottom:32px;text-align:center;font-weight:700;}");
            out.println(".accordion{margin-bottom:18px;}");
            out.println(".accordion-item{border-radius:10px;background:#faf5ff;margin-bottom:15px;box-shadow:0 5px 18px rgba(210,70,180,0.07);}");
            out.println(".accordion-header{cursor:pointer;padding:19px 27px;font-size:19px;font-weight:700;background:#f5576c;color:white;display:flex;align-items:center;justify-content:space-between;border-radius:10px 10px 0 0;}");
            out.println(".accordion-content{display:none;padding:28px 24px;}");
            out.println("table{width:100%;margin-bottom:22px;background:#fff8fa;border-radius:10px;box-shadow:0 2px 6px rgba(128,60,180,0.09);}");
            out.println("th,td{padding:12px 16px;text-align:center;font-size:16px;}");
            out.println("th{background:#f5576c;color:white;}");
            out.println("tr:nth-child(even){background:#fcedfc;}");
            out.println("tr:hover{background:#ffeef8;}");
            out.println("</style>");
            out.println("<script>");
            out.println("function toggleAccordion(idx){var content=document.getElementById('content'+idx);content.style.display=(content.style.display==='block')?'none':'block';}");
            out.println("</script>");
            out.println("</head><body>");
            out.println("<div class='container'>");
            out.println("<h2>Event Registrations Overview</h2>");
            out.println("<div class='accordion'>");

            int idx = 0;
            while(eventRs.next()){
                String eventId = eventRs.getString("event_id");
                String eventName = eventRs.getString("event_name");

                out.println("<div class='accordion-item'>");
                out.println("<div class='accordion-header' onclick='toggleAccordion("+idx+")'>"
                    + eventName + " <span style='font-size:22px;'>▼</span></div>");
                out.println("<div class='accordion-content' id='content"+idx+"'>");

                // Registered students
                out.println("<h3 style='color:#764ba2;margin:18px 0 10px;font-weight:700;font-size:18px;'>Registered Students</h3>");
                PreparedStatement regSt = con.prepareStatement("SELECT u.reg_no, u.name FROM users u INNER JOIN participants p ON u.reg_no=p.reg_no WHERE p.event_id=?;");
                regSt.setString(1, eventId);
                ResultSet regRs = regSt.executeQuery();

                out.println("<table><tr><th>Reg No</th><th>Name</th></tr>");
                boolean hasReg = false;
                while(regRs.next()){
                    hasReg = true;
                    out.println("<tr><td>"+regRs.getString("reg_no")+"</td><td>"+regRs.getString("name")+"</td></tr>");
                }
                if(!hasReg)
                    out.println("<tr><td colspan='2'>No registrations yet</td></tr>");
                out.println("</table>");

                // Not registered students
                out.println("<h3 style='color:#a336ac;margin:18px 0 10px;font-weight:700;font-size:18px;'>Not Registered</h3>");
                PreparedStatement notSt = con.prepareStatement(
                    "SELECT reg_no, name FROM users WHERE reg_no NOT IN (SELECT reg_no FROM participants WHERE event_id=?)");
                notSt.setString(1, eventId);
                ResultSet notRs = notSt.executeQuery();

                out.println("<table><tr><th>Reg No</th><th>Name</th></tr>");
                boolean hasNot = false;
                while(notRs.next()){
                    hasNot = true;
                    out.println("<tr><td>"+notRs.getString("reg_no")+"</td><td>"+notRs.getString("name")+"</td></tr>");
                }
                if(!hasNot)
                    out.println("<tr><td colspan='2'>All students registered</td></tr>");
                out.println("</table>");

                out.println("</div></div>");
                idx++;
            }
            out.println("</div>");
            out.println("<a href='adminHome.html' style='display:inline-block;margin-top:38px;padding:11px 26px;background:linear-gradient(135deg,#f093fb,#f5576c);color:white;text-decoration:none;font-weight:600;border-radius:8px;'>Back to Dashboard</a>");
            out.println("</div></body></html>");
        } catch(Exception e){
            throw new ServletException(e);
        }
    }
}
