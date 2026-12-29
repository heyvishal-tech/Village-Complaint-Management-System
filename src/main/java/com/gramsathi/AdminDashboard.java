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

@WebServlet("/admin-dashboard")
public class AdminDashboard extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        // Check admin session
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("adminId") == null) {
            response.sendRedirect(
                request.getContextPath() + "/admin-login.html"
            );
            return;
        }

        String sql = "SELECT id, user_id, title, category, description, "
                   + "village, status, created_at "
                   + "FROM complaints ORDER BY created_at DESC";

        StringBuilder html = new StringBuilder();

        html.append("<!DOCTYPE html>");
        html.append("<html><head>");
        html.append("<meta charset='UTF-8'>");
        html.append("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        html.append("<title>GramSathi Admin Dashboard</title>");

        // CSS
        html.append("<style>");

        html.append("body{font-family:Arial;background:#f0f7f2;padding:20px;}");
        html.append(".container{max-width:1200px;margin:auto;background:white;padding:25px;border-radius:10px;}");
        html.append("h1{color:#187344;text-align:center;}");
        html.append(".table-box{overflow-x:auto;}");
        html.append("table{width:100%;border-collapse:collapse;margin-top:25px;min-width:900px;}");
        html.append("th,td{padding:12px;border:1px solid #ddd;text-align:left;}");
        html.append("th{background:#187344;color:white;}");
        html.append("select{padding:8px;border-radius:5px;}");
        html.append("button{padding:9px 15px;background:#187344;color:white;border:0;border-radius:5px;cursor:pointer;}");
        html.append("button:hover{background:#105a33;}");
        html.append(".logout{display:inline-block;margin-top:20px;color:#187344;}");
        html.append(".message{background:#e2f5e9;color:#187344;padding:12px;border-radius:5px;}");

        html.append("</style></head><body>");

        html.append("<div class='container'>");

        html.append("<h1>GramSathi Admin Dashboard</h1>");
        html.append("<h3>All Village Complaints</h3>");

        // Update success message
        if ("1".equals(request.getParameter("updated"))) {
            html.append("<p class='message'>Complaint status updated successfully!</p>");
        }

        html.append("<div class='table-box'>");
        html.append("<table>");

        html.append("<tr>");
        html.append("<th>ID</th>");
        html.append("<th>User ID</th>");
        html.append("<th>Title</th>");
        html.append("<th>Category</th>");
        html.append("<th>Description</th>");
        html.append("<th>Village</th>");
        html.append("<th>Status</th>");
        html.append("<th>Date</th>");
        html.append("<th>Update</th>");
        html.append("</tr>");

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                html.append("<tr><td colspan='9'>Database connection failed.</td></tr>");
            } else {

                try (PreparedStatement ps = con.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {

                    boolean found = false;

                    while (rs.next()) {

                        found = true;

                        int id = rs.getInt("id");
                        String status = rs.getString("status");

                        html.append("<tr>");

                        html.append("<td>").append(id).append("</td>");

                        html.append("<td>")
                            .append(rs.getInt("user_id"))
                            .append("</td>");

                        html.append("<td>")
                            .append(escapeHtml(rs.getString("title")))
                            .append("</td>");

                        html.append("<td>")
                            .append(escapeHtml(rs.getString("category")))
                            .append("</td>");

                        html.append("<td>")
                            .append(escapeHtml(rs.getString("description")))
                            .append("</td>");

                        html.append("<td>")
                            .append(escapeHtml(rs.getString("village")))
                            .append("</td>");

                        html.append("<td>")
                            .append(escapeHtml(status))
                            .append("</td>");

                        html.append("<td>")
                            .append(rs.getTimestamp("created_at"))
                            .append("</td>");

                        // Update form for this complaint
                        html.append("<td>");

                        html.append("<form action='")
                            .append(request.getContextPath())
                            .append("/update-complaint' method='post'>");

                        html.append("<input type='hidden' name='complaintId' value='")
                            .append(id)
                            .append("'>");

                        html.append("<select name='status' required>");

                        String[] statuses = {
                            "Pending", "In Progress", "Resolved"
                        };

                        for (String option : statuses) {

                            html.append("<option value='")
                                .append(option)
                                .append("'");

                            if (option.equals(status)) {
                                html.append(" selected");
                            }

                            html.append(">")
                                .append(option)
                                .append("</option>");
                        }

                        html.append("</select><br><br>");

                        html.append("<button type='submit'>Update</button>");

                        html.append("</form>");

                        html.append("</td>");

                        html.append("</tr>");
                    }

                    if (!found) {
                        html.append("<tr><td colspan='9'>No complaints found.</td></tr>");
                    }
                }
            }

        } catch (Exception e) {

            e.printStackTrace();

            html.append("<tr><td colspan='9'>Unable to load complaints. Check the Eclipse Console.</td></tr>");
        }

        html.append("</table>");
        html.append("</div>");

        html.append("<a class='logout' href='")
            .append(request.getContextPath())
            .append("/admin-logout'>Logout</a>");

        html.append("</div>");
        html.append("</body></html>");

        response.getWriter().println(html.toString());
    }

    // Escape HTML special characters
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