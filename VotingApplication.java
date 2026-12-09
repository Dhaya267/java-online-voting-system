package com.codtech.voting;

import java.sql.*;
import java.util.Arrays;
import java.util.Scanner;

public class VotingApplication {
    private static final Scanner INPUT = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("==================================");
        System.out.println("       ONLINE VOTING SYSTEM");
        System.out.println("       Educational Demo Only");
        System.out.println("==================================");

        while (true) {
            System.out.println("\n1. Register voter");
            System.out.println("2. Login and vote");
            System.out.println("3. View results");
            System.out.println("0. Exit");
            System.out.print("Choose: ");
            String choice = INPUT.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> registerVoter();
                    case "2" -> loginAndVote();
                    case "3" -> showResults();
                    case "0" -> {
                        System.out.println("Thank you!");
                        return;
                    }
                    default -> System.out.println("Invalid option. Try again.");
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    private static void registerVoter() throws SQLException {
        System.out.print("Full name: ");
        String name = INPUT.nextLine().trim();
        System.out.print("Create username: ");
        String username = INPUT.nextLine().trim();
        System.out.print("Create password (minimum 6 characters): ");
        char[] password = INPUT.nextLine().toCharArray();

        if (name.isBlank() || username.isBlank() || password.length < 6) {
            System.out.println("Enter a name, username, and password of at least 6 characters.");
            Arrays.fill(password, '\0');
            return;
        }

        String salt = PasswordUtil.newSalt();
        String hash = PasswordUtil.hash(password, salt);
        Arrays.fill(password, '\0');

        String sql = "INSERT INTO voters(full_name, username, password_hash, password_salt) VALUES (?, ?, ?, ?)";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, username);
            ps.setString(3, hash);
            ps.setString(4, salt);
            ps.executeUpdate();
            System.out.println("Registration successful. You can now log in.");
        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("That username is already registered.");
        }
    }

    private static void loginAndVote() throws SQLException {
        System.out.print("Username: ");
        String username = INPUT.nextLine().trim();
        System.out.print("Password: ");
        char[] password = INPUT.nextLine().toCharArray();

        String sql = "SELECT voter_id, password_hash, password_salt FROM voters WHERE username = ?";
        int voterId;
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    Arrays.fill(password, '\0');
                    System.out.println("Invalid username or password.");
                    return;
                }
                String expectedHash = rs.getString("password_hash");
                String salt = rs.getString("password_salt");
                String actualHash = PasswordUtil.hash(password, salt);
                Arrays.fill(password, '\0');
                if (!java.security.MessageDigest.isEqual(
                        expectedHash.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                        actualHash.getBytes(java.nio.charset.StandardCharsets.UTF_8))) {
                    System.out.println("Invalid username or password.");
                    return;
                }
                voterId = rs.getInt("voter_id");
            }
        }

        if (hasVoted(voterId)) {
            System.out.println("This account has already voted.");
            return;
        }

        listCandidates();
        System.out.print("Enter candidate ID to cast your vote: ");
        String entered = INPUT.nextLine().trim();
        int candidateId;
        try {
            candidateId = Integer.parseInt(entered);
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid candidate ID.");
            return;
        }
        castVote(voterId, candidateId);
    }

    private static boolean hasVoted(int voterId) throws SQLException {
        String sql = "SELECT 1 FROM votes WHERE voter_id = ?";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, voterId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static void listCandidates() throws SQLException {
        String sql = "SELECT candidate_id, candidate_name, party_name FROM candidates ORDER BY candidate_id";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            System.out.println("\nCandidates:");
            while (rs.next()) {
                System.out.printf("%d. %s (%s)%n",
                        rs.getInt("candidate_id"),
                        rs.getString("candidate_name"),
                        rs.getString("party_name"));
            }
        }
    }

    private static void castVote(int voterId, int candidateId) throws SQLException {
        String sql = "INSERT INTO votes(voter_id, candidate_id) SELECT ?, candidate_id FROM candidates WHERE candidate_id = ?";
        try (Connection con = Database.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, voterId);
                ps.setInt(2, candidateId);
                int inserted = ps.executeUpdate();
                if (inserted == 1) {
                    con.commit();
                    System.out.println("Vote recorded successfully. Thank you!");
                } else {
                    con.rollback();
                    System.out.println("Invalid candidate ID. No vote was recorded.");
                }
            } catch (SQLException e) {
                con.rollback();
                if ("23000".equals(e.getSQLState())) {
                    System.out.println("This account has already voted.");
                } else {
                    throw e;
                }
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    private static void showResults() throws SQLException {
        String sql = "SELECT c.candidate_id, c.candidate_name, c.party_name, COUNT(v.vote_id) AS total_votes "
                   + "FROM candidates c LEFT JOIN votes v ON c.candidate_id = v.candidate_id "
                   + "GROUP BY c.candidate_id, c.candidate_name, c.party_name "
                   + "ORDER BY total_votes DESC, c.candidate_id";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            System.out.println("\n===== DEMO RESULTS =====");
            while (rs.next()) {
                System.out.printf("%s (%s): %d vote(s)%n",
                        rs.getString("candidate_name"),
                        rs.getString("party_name"),
                        rs.getInt("total_votes"));
            }
            System.out.println("========================");
        }
    }
}
