package com.goatedairlines.repository.impl;

import com.goatedairlines.mapper.UserMapper;
import com.goatedairlines.model.User;
import com.goatedairlines.repository.BaseRepository;
import com.goatedairlines.repository.interfaces.UserRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserRepositoryImpl extends BaseRepository implements UserRepository {

    @Override
    public User save(User user) {

        String sql = """
                INSERT INTO users
                (
                    full_name,
                    email,
                    password,
                    phone_number,
                    role,
                    status,
                    created_at,
                    updated_at
                )
                VALUES
                (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            preparedStatement.setString(1, user.getFullName());
            preparedStatement.setString(2, user.getEmail());
            preparedStatement.setString(3, user.getPassword());
            preparedStatement.setString(4, user.getPhoneNumber());
            preparedStatement.setString(5, user.getRole().name());
            preparedStatement.setString(6, user.getStatus().name());
            preparedStatement.setTimestamp(7, Timestamp.valueOf(user.getCreatedAt()));
            preparedStatement.setTimestamp(8, Timestamp.valueOf(user.getUpdatedAt()));

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected == 0) {
                throw new SQLException("Failed to save user.");
            }

            try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    user.setUserId(generatedKeys.getInt(1));
                }
            }

            return user;

        } catch (SQLException exception) {
            throw new RuntimeException("Error saving user.", exception);
        }
    }

    @Override
    public Optional<User> findById(Integer userId) {

        String sql = """
                SELECT *
                FROM users
                WHERE user_id = ?
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, userId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(UserMapper.map(resultSet));
                }

            }

        } catch (SQLException exception) {
            throw new RuntimeException("Error fetching user by ID.", exception);
        }

        return Optional.empty();
    }

    @Override
    public Optional<User> findByEmail(String email) {

        String sql = """
                SELECT *
                FROM users
                WHERE email = ?
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setString(1, email);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(UserMapper.map(resultSet));
                }

            }

        } catch (SQLException exception) {
            throw new RuntimeException("Error fetching user by email.", exception);
        }

        return Optional.empty();
    }

    @Override
    public List<User> findAll() {

        List<User> users = new ArrayList<>();

        String sql = """
                SELECT *
                FROM users
                ORDER BY full_name
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                users.add(UserMapper.map(resultSet));
            }

        } catch (SQLException exception) {
            throw new RuntimeException("Error fetching users.", exception);
        }

        return users;
    }

    @Override
    public User update(User user) {

        String sql = """
                UPDATE users
                SET
                    full_name = ?,
                    email = ?,
                    password = ?,
                    phone_number = ?,
                    role = ?,
                    status = ?,
                    updated_at = ?
                WHERE user_id = ?
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setString(1, user.getFullName());
            preparedStatement.setString(2, user.getEmail());
            preparedStatement.setString(3, user.getPassword());
            preparedStatement.setString(4, user.getPhoneNumber());
            preparedStatement.setString(5, user.getRole().name());
            preparedStatement.setString(6, user.getStatus().name());
            preparedStatement.setTimestamp(7, Timestamp.valueOf(user.getUpdatedAt()));
            preparedStatement.setInt(8, user.getUserId());

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected == 0) {
                throw new RuntimeException("User not found with ID: " + user.getUserId());
            }

            return user;

        } catch (SQLException exception) {
            throw new RuntimeException("Error updating user.", exception);
        }
    }

    @Override
    public boolean delete(Integer userId) {

        String sql = """
                DELETE FROM users
                WHERE user_id = ?
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, userId);

            return preparedStatement.executeUpdate() > 0;

        } catch (SQLException exception) {
            throw new RuntimeException("Error deleting user.", exception);
        }
    }
}