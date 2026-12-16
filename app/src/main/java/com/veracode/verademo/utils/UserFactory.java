package com.veracode.verademo.utils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.util.Base64;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;

public class UserFactory {
	private static final String COOKIE_NAME = "user";

	private static final Logger logger = LogManager.getLogger("VeraDemo:UserFactory");

	public static User createFromRequest(HttpServletRequest req) {
		Cookie cookie = getCookieFromRequestByName(req, COOKIE_NAME);

		if (cookie == null) {
			logger.info("No user cookie");
			return null;
		}

		if (cookie.getValue().isEmpty()) {
			logger.info("User cookie is empty");
			return null;
		}

		try {
			// Decode the Base64 encoded JSON string
			byte[] decodedBytes = Base64.getDecoder().decode(cookie.getValue());
			String jsonString = new String(decodedBytes, StandardCharsets.UTF_8);

			// Parse JSON to extract user data
			ObjectMapper mapper = new ObjectMapper();
			JsonNode jsonNode = mapper.readTree(jsonString);

			// Extract and validate required fields
			if (!jsonNode.has("userName") || !jsonNode.has("blabName") || !jsonNode.has("realName")) {
				logger.error("Missing required fields in user cookie");
				return null;
			}

			String userName = jsonNode.get("userName").asText();
			String hashedPassword = jsonNode.has("hashedPassword") ? jsonNode.get("hashedPassword").asText() : "";
			long dateCreatedMillis = jsonNode.has("dateCreated") ? jsonNode.get("dateCreated").asLong() : System.currentTimeMillis();
			Timestamp dateCreated = new Timestamp(dateCreatedMillis);

			Timestamp lastLogin = null;
			if (jsonNode.has("lastLogin") && !jsonNode.get("lastLogin").isNull()) {
				lastLogin = new Timestamp(jsonNode.get("lastLogin").asLong());
			}

			String blabName = jsonNode.get("blabName").asText();
			String realName = jsonNode.get("realName").asText();

			// Create User object with extracted data
			User user = new User(userName, hashedPassword, dateCreated, lastLogin, blabName, realName);

			// Set the hint if present
			if (jsonNode.has("hint") && !jsonNode.get("hint").isNull()) {
				user.setPasswordHint(jsonNode.get("hint").asText());
			}

			return user;

		} catch (IOException e) {
			logger.error("Failed to deserialize user from cookie", e);
			e.printStackTrace();
		} catch (Exception e) {
			logger.error("Unexpected error deserializing user", e);
			e.printStackTrace();
		}

		return null;
	}

	private static Cookie getCookieFromRequestByName(HttpServletRequest req, String username) {
		if (req == null) {
			logger.info("No request");
			return null;
		}

		Cookie[] cookies = req.getCookies();

		if (cookies == null) {
			logger.info("No cookies");
			return null;
		}

		for (int i = 0; i < cookies.length; i++) {
			if (cookies[i].getName().equals(username)) {
				return cookies[i];
			}
		}
		return null;
	}

	public static HttpServletResponse updateInResponse(User user, HttpServletResponse response) {
		try {
			// Build JSON manually to avoid exposing sensitive data
			StringBuilder json = new StringBuilder();
			json.append("{");
			json.append("\"userName\":\"").append(escapeJson(user.getUserName())).append("\",");
			json.append("\"hashedPassword\":\"").append(escapeJson(user.getPassword())).append("\",");
			json.append("\"hint\":\"").append(escapeJson(user.getPasswordHint())).append("\",");
			json.append("\"dateCreated\":").append(user.getDateCreated().getTime()).append(",");
			if (user.getLastLogin() != null) {
				json.append("\"lastLogin\":").append(user.getLastLogin().getTime()).append(",");
			} else {
				json.append("\"lastLogin\":null,");
			}
			json.append("\"blabName\":\"").append(escapeJson(user.getBlabName())).append("\",");
			json.append("\"realName\":\"").append(escapeJson(user.getRealName())).append("\"");
			json.append("}");

			// Encode JSON as Base64
			byte[] jsonBytes = json.toString().getBytes(StandardCharsets.UTF_8);
			String encodedValue = Base64.getEncoder().encodeToString(jsonBytes);

			Utils.setCookie(response, COOKIE_NAME, encodedValue);
		} catch (Exception e) {
			logger.error("Failed to serialize user to cookie", e);
			e.printStackTrace();
		}

		return response;
	}

	private static String escapeJson(String value) {
		if (value == null) {
			return "";
		}
		return value.replace("\\", "\\\\")
				.replace("\"", "\\\"")
				.replace("\n", "\\n")
				.replace("\r", "\\r")
				.replace("\t", "\\t");
	}
}
