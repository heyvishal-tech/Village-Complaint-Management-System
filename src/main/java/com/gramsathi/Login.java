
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

@WebServlet("/login")
public class Login extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        String sql = "SELECT id, fullname FROM users "
                   + "WHERE email = ? AND password = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                response.getWriter().println(
                    "Database connection failed!"
                );
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, email);
                ps.setString(2, password);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        HttpSession session = request.getSession();

                        session.setAttribute("userId", rs.getInt("id"));
                        session.setAttribute(
                            "fullname", rs.getString("fullname")
                        );

                        response.sendRedirect(
                            request.getContextPath() + "/dashboard.html"
                        );

                    } else {
                        response.getWriter().println(
                            "Invalid Email or Password!"
                        );
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println(
                "Login Error: " + e.getMessage()
            );
        }
    }
}
