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

public class ListenCommand implements BlabberCommand {
	private static final Logger logger = LogManager.getLogger("VeraDemo:ListenCommand");

	private Connection connect;

	private String username;

	public ListenCommand(Connection connect, String username) {
		super();
		this.connect = connect;
		this.username = username;
	}

	@Override
	public void execute(String blabberUsername) {
		String sqlQuery = "INSERT INTO listeners (blabber, listener, status) values (?, ?, 'Active');";
		logger.info(sqlQuery);
		PreparedStatement action;
		try {
			action = connect.prepareStatement(sqlQuery);

			action.setString(1, blabberUsername);
			action.setString(2, username);
			action.execute();

			sqlQuery = "SELECT blab_name FROM users WHERE username = ?";
			try {
				String safeBlabberUsername = URLEncoder.encode(Objects.toString(blabberUsername, ""), "UTF-8");
				logger.info("Query: " + sqlQuery + " with username: " + safeBlabberUsername);
			} catch (UnsupportedEncodingException ex) {
				logger.info("Query: " + sqlQuery);
			}
			try (PreparedStatement sqlStatement = connect.prepareStatement(sqlQuery)) {
				sqlStatement.setString(1, blabberUsername);
				try (ResultSet result = sqlStatement.executeQuery()) {
					result.next();

					/* START EXAMPLE VULNERABILITY */
					String event = username + " started listening to " + blabberUsername + " (" + result.getString(1) + ")";
					sqlQuery = "INSERT INTO users_history (blabber, event) VALUES (?, ?)";
					try {
						String safeUsername = URLEncoder.encode(Objects.toString(username, ""), "UTF-8");
						String safeEvent = URLEncoder.encode(Objects.toString(event, ""), "UTF-8");
						logger.info("Query: " + sqlQuery + " with blabber: " + safeUsername + " and event: " + safeEvent);
					} catch (UnsupportedEncodingException ex) {
						logger.info("Query: " + sqlQuery);
					}
					try (PreparedStatement historyStatement = connect.prepareStatement(sqlQuery)) {
						historyStatement.setString(1, username);
						historyStatement.setString(2, event);
						historyStatement.execute();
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
