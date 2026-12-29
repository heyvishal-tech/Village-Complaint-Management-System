
package com.gramsathi;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/contact")
public class Contact extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String fullname = request.getParameter("fullname");
        String email = request.getParameter("email");
        String mobile = request.getParameter("mobile");
        String subject = request.getParameter("subject");
        String message = request.getParameter("message");

        String sql = "INSERT INTO contact_messages "
                   + "(fullname, email, mobile, subject, message) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new ServletException("Database connection failed.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, fullname);
                ps.setString(2, email);
                ps.setString(3, mobile);
                ps.setString(4, subject);
                ps.setString(5, message);

                int result = ps.executeUpdate();

                if (result > 0) {
                    response.sendRedirect(
                        request.getContextPath() + "/contact.html?success=1"
                    );
                } else {
                    response.sendError(500, "Message could not be saved.");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw new ServletException("Unable to save contact message.", e);
        }
    }
}
