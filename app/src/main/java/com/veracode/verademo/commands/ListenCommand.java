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
				logger.info("Query: " + sqlQuery + ", username: " + URLEncoder.encode(Objects.toString(blabberUsername, ""), "UTF-8"));
			} catch (UnsupportedEncodingException e1) {
				logger.info("Query: " + sqlQuery);
			}
			try (Statement sqlStatement = connect.createStatement();
				 PreparedStatement selectStmt = connect.prepareStatement(sqlQuery)) {
				selectStmt.setString(1, blabberUsername);
				try (ResultSet result = selectStmt.executeQuery()) {
					result.next();

					/* START EXAMPLE VULNERABILITY */
					String event = username + " started listening to " + blabberUsername + " (" + result.getString(1) + ")";
					sqlQuery = "INSERT INTO users_history (blabber, event) VALUES (?, ?)";
					try {
						logger.info("Query: " + sqlQuery + ", blabber: " + URLEncoder.encode(Objects.toString(username, ""), "UTF-8") + ", event: " + URLEncoder.encode(Objects.toString(event, ""), "UTF-8"));
					} catch (UnsupportedEncodingException e1) {
						logger.info("Query: " + sqlQuery);
					}
					try (PreparedStatement insertStmt = connect.prepareStatement(sqlQuery)) {
						insertStmt.setString(1, username);
						insertStmt.setString(2, event);
						insertStmt.execute();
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
