package controller;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;
import java.sql.*;
import util.DBConnection;

@WebServlet("/ViewStudentDetailsServlet")
public class ViewStudentDetailsServlet extends HttpServlet {
private static final long serialVersionUID = 1L;
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String regNo = req.getParameter("reg_no");
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement st = con.prepareStatement("SELECT name, reg_no FROM users WHERE reg_no=?");
            st.setString(1, regNo);
            ResultSet rs = st.executeQuery();

            res.setContentType("text/html");
            PrintWriter out = res.getWriter();
            out.println("<!DOCTYPE html><html><head><title>Student Details</title>");
            out.println("<link href='https://fonts.googleapis.com/css2?family=Montserrat:wght@400;700&display=swap' rel='stylesheet'>");
            out.println("<style>");
            out.println("body {background: linear-gradient(135deg,#f093fb 0%,#f5576c 100%); font-family: 'Montserrat', Arial, sans-serif; margin:0;}");
            out.println(".card { margin: 60px auto; max-width:540px; background: #fff; border-radius:22px; box-shadow: 0 12px 38px rgba(210,70,180,0.13); padding:40px 38px; }");
            out.println("h2 {color:#f5576c; font-size:28px; text-align:left; letter-spacing:1.1px; margin-bottom:15px; font-weight:700;}");
            out.println("h3 {color:#764ba2; margin-top:32px; font-weight:700;}");
            out.println("p,strong {font-size:18px; color:#333; font-family:'Montserrat',sans-serif;}");
            out.println("table {margin-top:18px; background:#faf5ff; border-radius:10px; width:100%; font-size:17px; box-shadow: 0 10px 28px rgba(210,70,180,0.09)}");
            out.println("th,td {padding:13px 15px; text-align:center;}");
            out.println("th {background:#f5576c; color:#fff; border:none; font-weight:700;}");
            out.println("tr:nth-child(even){background:#fcedfc;}");
            out.println("tr:hover{background:#ffeef8;}");
            out.println(".btn { display:inline-block; margin-top:35px; padding:11px 23px; border-radius:7px; background:linear-gradient(135deg,#f093fb,#f5576c); color:#fff; font-weight:600; text-decoration:none; }");
            out.println("</style>");
            out.println("</head><body>");
            out.println("<div class='card'>");

            if(rs.next()){
                String name = rs.getString("name");
                out.println("<h2>Student Details</h2>");
                out.println("<p><strong>Name:</strong> " + name + "</p>");
                out.println("<p><strong>Registration No:</strong> " + regNo + "</p>");
            } else {
                out.print("<h2>Student not found!</h2>");
                out.print("<a class='btn' href='ViewStudentsServlet'>Back to List</a>");
                out.println("</div></body></html>");
                return;
            }

            PreparedStatement ev = con.prepareStatement(
                "SELECT e.event_id, e.event_name FROM events e INNER JOIN participants p ON e.event_id=p.event_id WHERE p.reg_no=?"
            );
            ev.setString(1, regNo);
            ResultSet evRs = ev.executeQuery();

            out.println("<h3>Events Registered</h3><table><tr><th>Event Name</th><th>Event ID</th></tr>");
            boolean hasEvents = false;
            while(evRs.next()){
                hasEvents = true;
                out.println("<tr><td>" + evRs.getString("event_name") + "</td><td>" + evRs.getString("event_id") + "</td></tr>");
            }
            if(!hasEvents) {
                out.println("<tr><td colspan='2'>No events registered</td></tr>");
            }
            out.println("</table>");
            out.println("<a class='btn' href='ViewStudentsServlet'>Back to List</a>");
            out.println("</div></body></html>");
        } catch(Exception e){
            throw new ServletException(e);
        }
    }
}
