
package com.gramsathi;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/my-complaints")
public class MyComplaints extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(
                request.getContextPath() + "/login.html"
            );
            return;
        }

        int userId = (Integer) session.getAttribute("userId");

        String sql = "SELECT id, title, category, village, status, created_at "
                   + "FROM complaints WHERE user_id = ? "
                   + "ORDER BY created_at DESC";

        StringBuilder html = new StringBuilder();

        html.append("<!DOCTYPE html><html><head>");
        html.append("<meta charset='UTF-8'>");
        html.append("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        html.append("<title>My Complaints - GramSathi</title>");

        html.append("<style>");
        html.append("body{font-family:Arial;background:#f0f7f2;margin:0;padding:25px;}");
        html.append(".container{max-width:1100px;margin:auto;background:white;padding:25px;border-radius:12px;}");
        html.append("h1{color:#187344;text-align:center;}");
        html.append("table{width:100%;border-collapse:collapse;margin-top:25px;}");
        html.append("th,td{padding:13px;border:1px solid #ddd;text-align:left;}");
        html.append("th{background:#187344;color:white;}");
        html.append(".status{padding:6px 10px;border-radius:5px;font-weight:bold;}");
        html.append(".pending{background:#fff0c2;color:#946200;}");
        html.append(".progress{background:#dcecff;color:#1455a0;}");
        html.append(".resolved{background:#d9f5df;color:#187344;}");
        html.append(".back{display:inline-block;margin-top:20px;color:#187344;text-decoration:none;}");
        html.append(".table-box{overflow-x:auto;}");
        html.append("@media(max-width:700px){body{padding:10px;}.container{padding:12px;}}");
        html.append("</style></head><body>");

        html.append("<div class='container'>");
        html.append("<h1>My Complaints</h1>");
        html.append("<p>Track the status of your village complaints.</p>");
        html.append("<div class='table-box'><table>");

        html.append("<tr>");
        html.append("<th>ID</th>");
        html.append("<th>Title</th>");
        html.append("<th>Category</th>");
        html.append("<th>Village</th>");
        html.append("<th>Status</th>");
        html.append("<th>Date</th>");
        html.append("</tr>");

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                html.append("<tr><td colspan='6'>Database connection failed.</td></tr>");
            } else {

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, userId);

                    try (ResultSet rs = ps.executeQuery()) {

                        boolean found = false;

                        while (rs.next()) {

                            found = true;

                            String status = rs.getString("status");
                            String statusClass = "pending";

                            if ("In Progress".equals(status)) {
                                statusClass = "progress";
                            } else if ("Resolved".equals(status)) {
                                statusClass = "resolved";
                            }

                            html.append("<tr>");

                            html.append("<td>").append(rs.getInt("id")).append("</td>");
                            html.append("<td>").append(escapeHtml(rs.getString("title"))).append("</td>");
                            html.append("<td>").append(escapeHtml(rs.getString("category"))).append("</td>");
                            html.append("<td>").append(escapeHtml(rs.getString("village"))).append("</td>");

                            html.append("<td><span class='status ")
                                .append(statusClass)
                                .append("'>")
                                .append(escapeHtml(status))
                                .append("</span></td>");

                            html.append("<td>")
                                .append(rs.getTimestamp("created_at"))
                                .append("</td>");

                            html.append("</tr>");
                        }

                        if (!found) {
                            html.append("<tr><td colspan='6'>You have not submitted any complaints yet.</td></tr>");
                        }
                    }
                }
            }

        } catch (Exception e) {

            e.printStackTrace();

            html.append("<tr><td colspan='6'>Unable to load complaints. Check the Eclipse Console.</td></tr>");
        }

        html.append("</table></div>");

        html.append("<a class='back' href='")
            .append(request.getContextPath())
            .append("/dashboard.html'>Back to Dashboard</a>");

        html.append("</div></body></html>");

        response.getWriter().println(html.toString());
    }

    private String escapeHtml(String value) {

        if (value == null) {
            return "";
        }

        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#x27;");
    }
}
