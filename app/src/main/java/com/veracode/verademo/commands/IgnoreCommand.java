package com.veracode.verademo.commands;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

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
			try (PreparedStatement sqlStatement = connect.prepareStatement(sqlQuery)) {

				// Sanitize for logging to prevent log injection
				try {
					String safeBlabberUsername = URLEncoder.encode(blabberUsername, "UTF-8");
					logger.info("SELECT blab_name FROM users WHERE username = " + safeBlabberUsername);
				} catch (UnsupportedEncodingException e) {
					logger.info("SELECT blab_name FROM users WHERE username = [encoded]");
				}

				sqlStatement.setString(1, blabberUsername);
				try (ResultSet result = sqlStatement.executeQuery()) {
					result.next();
					/* START EXAMPLE VULNERABILITY */
					String event = username + " is now ignoring " + blabberUsername + " (" + result.getString(1) + ")";

					// Use PreparedStatement to prevent SQL injection
					sqlQuery = "INSERT INTO users_history (blabber, event) VALUES (?, ?)";

					// Sanitize for logging to prevent log injection
					try {
						String safeUsername = URLEncoder.encode(username, "UTF-8");
						String safeEvent = URLEncoder.encode(event, "UTF-8");
						logger.info("INSERT INTO users_history (blabber, event) VALUES (" + safeUsername + ", " + safeEvent + ")");
					} catch (UnsupportedEncodingException e) {
						logger.info("INSERT INTO users_history (blabber, event) VALUES ([encoded], [encoded])");
					}

					try (PreparedStatement insertStatement = connect.prepareStatement(sqlQuery)) {
						insertStatement.setString(1, username);
						insertStatement.setString(2, event);
						insertStatement.execute();
					}
					/* END EXAMPLE VULNERABILITY */
				}
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

}
