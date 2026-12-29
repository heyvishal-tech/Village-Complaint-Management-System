
package com.gramsathi;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/complaint")
public class Complaint extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        // Check user session
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(
                request.getContextPath() + "/login.html"
            );
            return;
        }

        int userId = (Integer) session.getAttribute("userId");

        // Get form data
        String title = request.getParameter("title");
        String category = request.getParameter("category");
        String village = request.getParameter("village");
        String description = request.getParameter("description");

        String sql = "INSERT INTO complaints "
                   + "(user_id, title, category, village, description) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                response.getWriter().println(
                    "Database connection failed!"
                );
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, userId);
                ps.setString(2, title);
                ps.setString(3, category);
                ps.setString(4, village);
                ps.setString(5, description);

                int result = ps.executeUpdate();

                if (result > 0) {
                    response.getWriter().println(
                        "<h2>Complaint Submitted Successfully!</h2>"
                        + "<a href='dashboard.html'>Go to Dashboard</a>"
                    );
                } else {
                    response.getWriter().println(
                        "Complaint submission failed!"
                    );
                }
            }

        } catch (Exception e) {
            e.printStackTrace();

            response.getWriter().println(
                "Error: " + e.getMessage()
            );
        }
    }
}
