package com.goatedairlines.repository.impl;

import com.goatedairlines.mapper.AirportMapper;
import com.goatedairlines.model.Airport;
import com.goatedairlines.repository.BaseRepository;
import com.goatedairlines.repository.interfaces.AirportRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AirportRepositoryImpl extends BaseRepository implements AirportRepository {

    @Override
    public Airport save(Airport airport) {

        String sql = """
                INSERT INTO airports
                (
                    airport_code,
                    airport_name,
                    city,
                    state,
                    country
                )
                VALUES
                (?, ?, ?, ?, ?)
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            preparedStatement.setString(1, airport.getAirportCode());
            preparedStatement.setString(2, airport.getAirportName());
            preparedStatement.setString(3, airport.getCity());
            preparedStatement.setString(4, airport.getState());
            preparedStatement.setString(5, airport.getCountry());

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected == 0) {
                throw new SQLException("Failed to save airport.");
            }

            try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {

                if (generatedKeys.next()) {
                    airport.setAirportId(generatedKeys.getInt(1));
                }

            }

            return airport;

        } catch (SQLException exception) {
            throw new RuntimeException("Error saving airport.", exception);
        }
    }

    @Override
    public Optional<Airport> findById(Integer airportId) {

        String sql = """
                SELECT *
                FROM airports
                WHERE airport_id = ?
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, airportId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(AirportMapper.map(resultSet));
                }

            }

        } catch (SQLException exception) {
            throw new RuntimeException("Error fetching airport by ID.", exception);
        }

        return Optional.empty();
    }

    @Override
    public List<Airport> findAll() {

        List<Airport> airports = new ArrayList<>();

        String sql = """
                SELECT *
                FROM airports
                ORDER BY airport_id
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                airports.add(AirportMapper.map(resultSet));
            }

        } catch (SQLException exception) {
            throw new RuntimeException("Error fetching airports.", exception);
        }

        return airports;
    }

    @Override
    public Airport update(Airport airport) {

        String sql = """
                UPDATE airports
                SET
                    airport_code = ?,
                    airport_name = ?,
                    city = ?,
                    state = ?,
                    country = ?
                WHERE airport_id = ?
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setString(1, airport.getAirportCode());
            preparedStatement.setString(2, airport.getAirportName());
            preparedStatement.setString(3, airport.getCity());
            preparedStatement.setString(4, airport.getState());
            preparedStatement.setString(5, airport.getCountry());
            preparedStatement.setInt(6, airport.getAirportId());

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected == 0) {
                throw new RuntimeException("Airport not found with ID: " + airport.getAirportId());
            }

            return airport;

        } catch (SQLException exception) {
            throw new RuntimeException("Error updating airport.", exception);
        }
    }

    @Override
    public boolean delete(Integer airportId) {

        String sql = """
                DELETE FROM airports
                WHERE airport_id = ?
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, airportId);

            return preparedStatement.executeUpdate() > 0;

        } catch (SQLException exception) {
            throw new RuntimeException("Error deleting airport.", exception);
        }
    }
}