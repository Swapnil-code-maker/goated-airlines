package com.goatedairlines.mapper;

import com.goatedairlines.model.Airport;

import java.sql.ResultSet;
import java.sql.SQLException;

public final class AirportMapper {

    private AirportMapper() {
    }

    public static Airport map(ResultSet resultSet) throws SQLException {

        Airport airport = new Airport();

        airport.setAirportId(resultSet.getInt("airport_id"));
        airport.setAirportCode(resultSet.getString("airport_code"));
        airport.setAirportName(resultSet.getString("airport_name"));
        airport.setCity(resultSet.getString("city"));
        airport.setState(resultSet.getString("state"));
        airport.setCountry(resultSet.getString("country"));

        return airport;
    }
}