/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controllers;

import business.Review;
import business.User;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import data.MovieDB;
import data.UserDB;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.time.Year;
import java.util.LinkedHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.naming.NamingException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 *
 * @author Fred Scott Southeast Community College INFO
 */
public class API extends HttpServlet {

	private static final Logger LOG = Logger.getLogger(API.class.getName());

	/**
	 * Handles the HTTP <code>GET</code> method.
	 *
	 * @param request servlet request
	 * @param response servlet response
	 * @throws ServletException if a servlet-specific error occurs
	 * @throws IOException if an I/O error occurs
	 */
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String uri = request.getRequestURI();
		String[] parts = uri.split("/");

		GsonBuilder gsonBuilder = new GsonBuilder();
		Gson gson = gsonBuilder.setPrettyPrinting().create();
		String json = "";
		int code = 200;
		PrintWriter out = response.getWriter();

		try {
			if ("users".equals(parts[3]) && parts.length == 4) {
				LinkedHashMap<Integer, User> users = UserDB.getAllUsers();
				json = gson.toJson(users);
			} else if ("users".equals(parts[3]) && parts.length == 5) {
				int id = Integer.parseInt(parts[4]);

				//NOT GOOD efficiency
				//would prefer DB method for returning single user from ID
				LinkedHashMap<Integer, User> users = UserDB.getAllUsers();
				if (users.containsKey(id)) {
					json = gson.toJson(users.get(id));
				} else {
					code = 404;
					json = "{\"message\": \"No user at id: " + parts[4] + "\"}";
				}

			}

		} catch (NamingException | SQLException ex) {
			LOG.log(Level.SEVERE, "***DB FAIL :(", ex);
			//FAIL do fail stuff
			code = 500;
			json = "{\"message\": \"DB down, try later.\"}";
		} catch (NumberFormatException ex) {
			code = 400;
			json = "{\"message\": \"Invalid URI: " + parts[4] + "\"}";
		}

		response.setStatus(code);
		out.write(json);

	}

	/**
	 * Handles the HTTP <code>POST</code> method.
	 *
	 * @param request servlet request
	 * @param response servlet response
	 * @throws ServletException if a servlet-specific error occurs
	 * @throws IOException if an I/O error occurs
	 */
	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		String uri = request.getRequestURI();
		String[] parts = uri.split("/");

		GsonBuilder gsonBuilder = new GsonBuilder();
		Gson gson = gsonBuilder.setPrettyPrinting().create();
		String json = "";
		int code = 200;
		PrintWriter out = response.getWriter();

		try {
			if ("users".equals(parts[3]) && parts.length == 4) {
				//users last, post new user
				JsonObject data = new Gson().fromJson(request.getReader(), JsonObject.class);
				String email = data.get("email").getAsString();
				String firstName = data.get("firstName").getAsString();
				String lastName = data.get("lastName").getAsString();
				String username = data.get("username").getAsString();
				String hash = data.get("hash").getAsString();
				User newUser = new User(email, firstName, lastName, username, hash);
				int key = UserDB.insertIntoUser(newUser);

				json = "{\"message\": \"User posted at: " + key + "\"}";
			} else if ("users".equals(parts[3]) && parts.length == 5) {
				code = 400;
				json = "{\"message\": \"Can't POST to id: " + parts[4] + "\"}";
			} else if ("reviews".equals(parts[3]) && parts.length == 4) {
				JsonObject data = new Gson().fromJson(request.getReader(), JsonObject.class);

				Integer ratingID = data.get("ratingID").getAsInt();
				Integer movieID = data.get("movieID").getAsInt();
				Integer userID = data.get("userID").getAsInt();
				Integer rating = data.get("rating").getAsInt();

				Review newReview = new Review(ratingID, movieID, userID, rating);
				int key = MovieDB.insertReview(newReview);

				json = "{\"message\": \"Review added\", \n\"location\": \"http://localhost:8080/practice6EthanRiegsecker/API/users/" + key + "\"}";
			} else if ("reviews".equals(parts[3]) && parts.length == 5) {
				code = 400;
				json = "{\"message\": \"Can't POST to id: " + parts[4] + "\"}";
			}

		} catch (java.sql.SQLIntegrityConstraintViolationException ex) {
			LOG.log(Level.SEVERE, "***dupe:(", ex);
			//FAIL do fail stuff
			code = 500;
			json = "{\"message\": \"username already taken\"}";
		} catch (NamingException | SQLException ex) {
			LOG.log(Level.SEVERE, "***DB FAIL :(", ex);
			//FAIL do fail stuff
			code = 500;
			json = "{\"message\": \"DB down, try later.\"}";
		} catch (NumberFormatException ex) {
			code = 400;
			json = "{\"message\": \"Invalid URI: " + parts[4] + "\"}";
		}

		response.setStatus(code);
		out.write(json);
	}

	protected void doDelete(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		String uri = request.getRequestURI();
		String[] parts = uri.split("/");

		GsonBuilder gsonBuilder = new GsonBuilder();
		Gson gson = gsonBuilder.setPrettyPrinting().create();
		String json = "";
		int code = 200;
		PrintWriter out = response.getWriter();

		try {
			if ("reviews".equals(parts[3]) && parts.length == 5) {
				int reviewIDtoDelete = Integer.parseInt(parts[4]);

				MovieDB.deleteReview(reviewIDtoDelete);
				
				json = "{\"message\": \"Review deleted at: " + reviewIDtoDelete + "\"}";
			}
		} catch (NamingException | SQLException ex) {
			LOG.log(Level.SEVERE, "***DB FAIL :(", ex);
			//FAIL do fail stuff
			code = 500;
			json = "{\"message\": \"DB down, try later.\"}";
		} catch (NumberFormatException ex) {
			code = 400;
			json = "{\"message\": \"Invalid URI: " + parts[4] + "\"}";
		}

		response.setStatus(code);
		out.write(json);
	}

	/**
	 * Returns a short description of the servlet.
	 *
	 * @return a String containing servlet description
	 */
	@Override
	public String getServletInfo() {
		return "Short description";
	}// </editor-fold>

}
