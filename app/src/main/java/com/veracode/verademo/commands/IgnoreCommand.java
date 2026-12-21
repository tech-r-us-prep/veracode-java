package com.veracode.verademo.commands;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Objects;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

public class IgnoreCommand implements BlabberCommand {
	private static final Logger logger = LogManager.getLogger("VeraDemo:IgnoreCommand");

	private Connection connect;

	private String username;

	public IgnoreCommand(Connection connect, String username) {
		super();
		this.connect = connect;
		this.username = username;
	}

	@Override
	public void execute(String blabberUsername) {
		String sqlQuery = "DELETE FROM listeners WHERE blabber=? AND listener=?;";
		logger.info(sqlQuery);
		PreparedStatement action;
		try {
			action = connect.prepareStatement(sqlQuery);

			action.setString(1, blabberUsername);
			action.setString(2, username);
			action.execute();

			// Use PreparedStatement to prevent SQL injection
			sqlQuery = "SELECT blab_name FROM users WHERE username = ?";
			// Sanitize for logging
			try {
				String safeBlabberUsername = URLEncoder.encode(Objects.toString(blabberUsername, ""), "UTF-8");
				logger.info("Executing query for user: " + safeBlabberUsername);
			} catch (UnsupportedEncodingException e) {
				logger.info("Executing query for user");
			}

			// Use try-with-resources to ensure Statement and ResultSet are closed
			try (PreparedStatement sqlStatement = connect.prepareStatement(sqlQuery)) {
				sqlStatement.setString(1, blabberUsername);
				try (ResultSet result = sqlStatement.executeQuery()) {
					result.next();

					/* START EXAMPLE VULNERABILITY - NOW FIXED */
					String event = username + " is now ignoring " + blabberUsername + " (" + result.getString(1) + ")";

					// Sanitize for logging
					try {
						String safeEvent = URLEncoder.encode(Objects.toString(event, ""), "UTF-8");
						logger.info("Event: " + safeEvent);
					} catch (UnsupportedEncodingException e) {
						logger.info("Event logged");
					}

					// Use PreparedStatement to prevent SQL injection
					sqlQuery = "INSERT INTO users_history (blabber, event) VALUES (?, ?)";
					try (PreparedStatement insertStatement = connect.prepareStatement(sqlQuery)) {
						insertStatement.setString(1, username);
						insertStatement.setString(2, event);
						insertStatement.execute();
					}
					/* END EXAMPLE VULNERABILITY - NOW FIXED */
				}
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

}
