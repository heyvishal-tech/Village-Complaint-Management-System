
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

@WebServlet("/profile")
public class Profile extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login.html");
            return;
        }

        int userId = (Integer) session.getAttribute("userId");

        String sql = "SELECT fullname, email, mobile, village "
                   + "FROM users WHERE id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                response.getWriter().println("Database connection failed!");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, userId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        String name = escapeHtml(rs.getString("fullname"));
                        String email = escapeHtml(rs.getString("email"));
                        String mobile = escapeHtml(rs.getString("mobile"));
                        String village = escapeHtml(rs.getString("village"));

                        String context = request.getContextPath();

                        StringBuilder html = new StringBuilder();

                        html.append("<!DOCTYPE html><html><head>");
                        html.append("<meta charset='UTF-8'>");
                        html.append("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
                        html.append("<title>My Profile - GramSathi</title>");

                        html.append("<style>");

                        html.append("*{box-sizing:border-box;margin:0;padding:0;}");

                        html.append("body{font-family:Arial,sans-serif;");
                        html.append("background:#f0f8f2;color:#263b32;}");

                        html.append(".navbar{background:white;padding:18px 7%;");
                        html.append("display:flex;justify-content:space-between;");
                        html.append("align-items:center;box-shadow:0 2px 10px #0001;}");

                        html.append(".logo{font-size:27px;font-weight:bold;color:#187344;}");

                        html.append(".navbar a{color:#187344;text-decoration:none;");
                        html.append("margin-left:20px;font-weight:bold;}");

                        html.append(".banner{margin:25px auto;max-width:1200px;");
                        html.append("padding:45px 30px;border-radius:18px;");
                        html.append("background:linear-gradient(110deg,#075c35,#36a76c);");
                        html.append("color:white;text-align:center;}");

                        html.append(".banner h1{font-size:36px;margin-bottom:10px;}");

                        html.append(".container{max-width:1000px;margin:35px auto;");
                        html.append("padding:20px;}");

                        html.append(".profile-card{background:white;border-radius:20px;");
                        html.append("padding:35px;display:grid;");
                        html.append("grid-template-columns:280px 1fr;");
                        html.append("gap:35px;align-items:center;");
                        html.append("box-shadow:0 8px 30px #0001;}");

                        html.append(".left{text-align:center;}");

                        html.append(".profile-img{width:190px;height:190px;");
                        html.append("border-radius:50%;object-fit:cover;");
                        html.append("border:6px solid #18834d;");
                        html.append("box-shadow:0 5px 15px #0002;}");

                        html.append(".left h2{color:#187344;margin:18px 0 8px;}");

                        html.append(".badge{display:inline-block;");
                        html.append("background:#e0f5e8;color:#187344;");
                        html.append("padding:9px 18px;border-radius:25px;");
                        html.append("font-weight:bold;}");

                        html.append(".info h2{background:#187344;color:white;");
                        html.append("padding:17px;border-radius:10px;");
                        html.append("margin-bottom:20px;}");

                        html.append(".detail{padding:17px;margin-bottom:12px;");
                        html.append("background:#f5faf6;border-radius:10px;");
                        html.append("border:1px solid #e0eee5;}");

                        html.append(".detail span{display:block;color:#668071;");
                        html.append("font-size:14px;margin-bottom:7px;}");

                        html.append(".detail strong{font-size:17px;color:#263b32;}");

                        html.append(".back{display:inline-block;margin-top:25px;");
                        html.append("background:#187344;color:white;");
                        html.append("padding:14px 25px;border-radius:8px;");
                        html.append("text-decoration:none;font-weight:bold;");
                        html.append("transition:.3s;}");

                        html.append(".back:hover{background:#105832;");
                        html.append("transform:translateY(-3px);}");

                        html.append(".footer{text-align:center;padding:25px;");
                        html.append("color:#187344;}");

                        html.append("@media(max-width:700px){");
                        html.append(".navbar{flex-direction:column;gap:15px;}");
                        html.append(".navbar a{margin:5px;}");
                        html.append(".profile-card{grid-template-columns:1fr;");
                        html.append("padding:22px;}");
                        html.append(".banner h1{font-size:28px;}");
                        html.append(".container{padding:10px;}");
                        html.append("}");

                        html.append("</style></head><body>");

                        html.append("<nav class='navbar'>");
                        html.append("<div class='logo'>🍃 GramSathi</div>");
                        html.append("<div>");
                        html.append("<a href='").append(context).append("/'>Home</a>");
                        html.append("<a href='").append(context).append("/dashboard.html'>Dashboard</a>");
                        html.append("<a href='").append(context).append("/logout'>Logout</a>");
                        html.append("</div></nav>");

                        html.append("<section class='banner'>");
                        html.append("<h1>My Profile</h1>");
                        html.append("<p>Your Information, Our Responsibility</p>");
                        html.append("</section>");

                        html.append("<div class='container'>");
                        html.append("<div class='profile-card'>");

                        html.append("<div class='left'>");
                        html.append("<img class='profile-img' src='");
                        html.append(context).append("/images/profile.png' ");
                        html.append("alt='Profile Photo'>");
                        html.append("<h2>").append(name).append("</h2>");
                        html.append("<span class='badge'>Registered User</span>");
                        html.append("<p style='margin-top:18px;color:#187344;'>");
                        html.append("Together for a Better Village</p>");
                        html.append("</div>");

                        html.append("<div class='info'>");
                        html.append("<h2>Personal Information</h2>");

                        html.append("<div class='detail'><span>Full Name</span>");
                        html.append("<strong>").append(name).append("</strong></div>");

                        html.append("<div class='detail'><span>Email Address</span>");
                        html.append("<strong>").append(email).append("</strong></div>");

                        html.append("<div class='detail'><span>Mobile Number</span>");
                        html.append("<strong>").append(mobile).append("</strong></div>");

                        html.append("<div class='detail'><span>Village</span>");
                        html.append("<strong>").append(village).append("</strong></div>");

                        html.append("<a class='back' href='");
                        html.append(context).append("/dashboard.html'>");
                        html.append("← Back to Dashboard</a>");
                        
                        html.append("<a class='back' href='");
                        html.append(context).append("/edit-profile'>");
                        html.append("✏ Edit Profile</a>");

                        html.append("</div></div></div>");

                        html.append("<footer class='footer'>");
                        html.append("© 2026 GramSathi | Your Village, Your Voice");
                        html.append("</footer>");

                        html.append("</body></html>");

                        response.getWriter().println(html.toString());

                    } else {
                        response.getWriter().println("User not found!");
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("Something went wrong!");
        }
    }

    private String escapeHtml(String value) {
        if (value == null) return "";

        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#x27;");
    }
}
