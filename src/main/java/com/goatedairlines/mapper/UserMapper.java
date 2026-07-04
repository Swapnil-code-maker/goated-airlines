package com.goatedairlines.mapper;

import com.goatedairlines.enums.UserRole;
import com.goatedairlines.enums.UserStatus;
import com.goatedairlines.model.User;

import java.sql.ResultSet;
import java.sql.SQLException;

public final class UserMapper {

    private UserMapper() {
    }

    public static User map(ResultSet resultSet) throws SQLException {

        User user = new User();

        user.setUserId(resultSet.getInt("user_id"));
        user.setFullName(resultSet.getString("full_name"));
        user.setEmail(resultSet.getString("email"));
        user.setPassword(resultSet.getString("password"));
        user.setPhoneNumber(resultSet.getString("phone_number"));

        user.setRole(
                UserRole.valueOf(resultSet.getString("role"))
        );

        user.setStatus(
                UserStatus.valueOf(resultSet.getString("status"))
        );

        user.setCreatedAt(
                resultSet.getTimestamp("created_at").toLocalDateTime()
        );

        user.setUpdatedAt(
                resultSet.getTimestamp("updated_at").toLocalDateTime()
        );

        return user;
    }
}