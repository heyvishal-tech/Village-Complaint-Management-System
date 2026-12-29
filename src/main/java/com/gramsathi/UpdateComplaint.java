package com.gramsathi;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/update-complaint")
public class UpdateComplaint extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        // Check admin session
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("adminId") == null) {

            response.sendRedirect(
                request.getContextPath() + "/admin-login.html"
            );

            return;
        }

        // Get form values
        String complaintId = request.getParameter("complaintId");
        String status = request.getParameter("status");

        // Validate input
        if (complaintId == null || status == null) {
            response.sendError(400, "Complaint ID or status is missing.");
            return;
        }

        int id;

        try {
            id = Integer.parseInt(complaintId);

            if (id <= 0) {
                response.sendError(400, "Invalid complaint ID.");
                return;
            }

        } catch (NumberFormatException e) {
            response.sendError(400, "Invalid complaint ID.");
            return;
        }

        if (!(status.equals("Pending")
                || status.equals("In Progress")
                || status.equals("Resolved"))) {

            response.sendError(400, "Invalid complaint status.");
            return;
        }

        // SQL query
        String sql = "UPDATE complaints SET status = ? WHERE id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new ServletException("Database connection failed.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, status);
                ps.setInt(2, id);

                int rows = ps.executeUpdate();

                if (rows > 0) {

                    System.out.println("Complaint updated successfully!");

                } else {

                    System.out.println(
                        "No complaint row changed. Check whether the ID exists or the status was already selected."
                    );
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();

            throw new ServletException(
                "Database error while updating complaint.", e
            );
        }

        // Return to Admin Dashboard
        response.sendRedirect(
            request.getContextPath() + "/admin-dashboard?updated=1"
        );
    }
}