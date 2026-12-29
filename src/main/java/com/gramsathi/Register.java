
package com.gramsathi;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/register")
public class Register extends HttpServlet {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        String fullname = request.getParameter("fullname");
        String email = request.getParameter("email");
        String mobile = request.getParameter("mobile");
        String village = request.getParameter("village");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        if (password == null || !password.equals(confirmPassword)) {
            response.getWriter().println("Passwords do not match!");
            return;
        }

        String sql = "INSERT INTO users "
                + "(fullname, email, mobile, village, password) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                response.getWriter().println(
                    "Database connection failed! Check DBConnection.java"
                );
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, fullname);
                ps.setString(2, email);
                ps.setString(3, mobile);
                ps.setString(4, village);
                ps.setString(5, password);

                int result = ps.executeUpdate();

                if (result > 0) {
                    response.sendRedirect(
                        request.getContextPath() + "/login.html"
                    );
                } else {
                    response.getWriter().println("Registration Failed!");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println(
                "Registration Error: " + e.getMessage()
            );
        }
    }
}
