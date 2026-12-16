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

			sqlQuery = "SELECT blab_name FROM users WHERE username = ?";
			try (Statement sqlStatement = connect.createStatement();
			     PreparedStatement selectStmt = connect.prepareStatement(sqlQuery)) {

				selectStmt.setString(1, blabberUsername);
				try {
					String safeBlabberUsername = URLEncoder.encode(Objects.toString(blabberUsername, ""), "UTF-8");
					logger.info("SELECT blab_name FROM users WHERE username = " + safeBlabberUsername);
				} catch (UnsupportedEncodingException e) {
					logger.info("SELECT blab_name FROM users WHERE username = [encoded]");
				}

				try (ResultSet result = selectStmt.executeQuery()) {
					result.next();

					/* START EXAMPLE VULNERABILITY */
					String event = username + " is now ignoring " + blabberUsername + " (" + result.getString(1) + ")";
					String insertQuery = "INSERT INTO users_history (blabber, event) VALUES (?, ?)";
					try (PreparedStatement insertStmt = connect.prepareStatement(insertQuery)) {
						insertStmt.setString(1, username);
						insertStmt.setString(2, event);

						try {
							String safeUsername = URLEncoder.encode(Objects.toString(username, ""), "UTF-8");
							String safeEvent = URLEncoder.encode(Objects.toString(event, ""), "UTF-8");
							logger.info("INSERT INTO users_history (blabber, event) VALUES (" + safeUsername + ", " + safeEvent + ")");
						} catch (UnsupportedEncodingException e) {
							logger.info("INSERT INTO users_history (blabber, event) VALUES ([encoded], [encoded])");
						}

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
