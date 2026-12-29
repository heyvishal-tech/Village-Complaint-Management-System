
package com.gramsathi;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/edit-profile")
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 6 * 1024 * 1024)
public class EditProfile extends HttpServlet {

	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		response.setContentType("text/html;charset=UTF-8");

		HttpSession session = request.getSession(false);

		if (session == null || session.getAttribute("userId") == null) {
			response.sendRedirect(request.getContextPath() + "/login.html");
			return;
		}

		int userId = (Integer) session.getAttribute("userId");

		String sql = "SELECT fullname, email, mobile, village FROM users WHERE id=?";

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

						String html = "<!DOCTYPE html><html><head>" + "<meta charset='UTF-8'>"
								+ "<meta name='viewport' content='width=device-width, initial-scale=1.0'>"
								+ "<title>Edit Profile - GramSathi</title>" + "<style>"
								+ "body{font-family:Arial;background:#eff8f1;margin:0;padding:25px;}"
								+ ".container{max-width:550px;margin:35px auto;background:white;"
								+ "padding:30px;border-radius:15px;box-shadow:0 5px 20px #0001;}"
								+ "h1{text-align:center;color:#187344;margin-bottom:10px;}"
								+ ".subtitle{text-align:center;color:#777;margin-bottom:25px;}"
								+ "label{display:block;margin:15px 0 7px;font-weight:bold;color:#315b43;}"
								+ "input{width:100%;padding:13px;border:1px solid #cbded0;"
								+ "border-radius:7px;font-size:15px;box-sizing:border-box;}"
								+ "input:focus{outline:none;border-color:#187344;}"
								+ "button{width:100%;padding:14px;background:#187344;color:white;"
								+ "border:0;border-radius:7px;font-size:16px;font-weight:bold;"
								+ "margin-top:25px;cursor:pointer;}" + "button:hover{background:#105832;}"
								+ ".back{display:block;text-align:center;margin-top:18px;"
								+ "color:#187344;text-decoration:none;}" + "</style></head><body>" +

								"<div class='container'>" + "<h1>Edit My Profile</h1>"
								+ "<p class='subtitle'>Update your personal information</p>" +

								"<form action='" + context
								+ "/edit-profile' method='post' enctype='multipart/form-data'>" +

								"<label>Full Name</label>" + "<input type='text' name='fullname' value='" + name
								+ "' required>" +

								"<label>Email Address</label>" + "<input type='email' value='" + email + "' disabled>" +

								"<label>Mobile Number</label>" + "<input type='tel' name='mobile' value='" + mobile
								+ "' pattern='[0-9]{10}' maxlength='10' required>" +

								"<label>Village</label>" + "<input type='text' name='village' value='" + village
								+ "' required>" +

								"<label>Profile Photo</label>"
								+ "<input type='file' name='profilePhoto' accept='image/png,image/jpeg,image/webp'>" +

								"<button type='submit'>Save Changes</button>" + "</form>" +

								"<a class='back' href='" + context + "/profile'>Back to Profile</a>"
								+ "</div></body></html>";

						response.getWriter().println(html);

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

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		request.setCharacterEncoding("UTF-8");

		HttpSession session = request.getSession(false);

		if (session == null || session.getAttribute("userId") == null) {
			response.sendRedirect(request.getContextPath() + "/login.html");
			return;
		}

		int userId = (Integer) session.getAttribute("userId");

		String fullname = request.getParameter("fullname");
		String mobile = request.getParameter("mobile");
		String village = request.getParameter("village");

		if (fullname == null || fullname.trim().isEmpty() || mobile == null || !mobile.matches("[0-9]{10}")
				|| village == null || village.trim().isEmpty()) {

			response.sendRedirect(request.getContextPath() + "/edit-profile?error=1");
			return;
		}

		String sql = "UPDATE users SET fullname=?, mobile=?, village=? WHERE id=?";

		try (Connection con = DBConnection.getConnection()) {

			if (con == null) {
				response.getWriter().println("Database connection failed!");
				return;
			}

			try (PreparedStatement ps = con.prepareStatement(sql)) {

				ps.setString(1, fullname.trim());
				ps.setString(2, mobile.trim());
				ps.setString(3, village.trim());
				ps.setInt(4, userId);

				int result = ps.executeUpdate();

				if (result > 0) {
					session.setAttribute("fullname", fullname.trim());
					response.sendRedirect(request.getContextPath() + "/profile?updated=1");
				} else {
					response.getWriter().println("Profile was not updated.");
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
			response.getWriter().println("Unable to update profile!");
		}
	}

	private String escapeHtml(String value) {
		if (value == null)
			return "";

		return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
				.replace("'", "&#x27;");
	}
}
