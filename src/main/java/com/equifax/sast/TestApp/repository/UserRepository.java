package com.equifax.sast.TestApp.repository;

import com.equifax.sast.TestApp.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepository {

    private final JdbcTemplate template;

    public UserRepository(JdbcTemplate template) {
        this.template = template;
    }

    public int weakSaveUser(User user) {
        String sql = "INSERT INTO users (username, password) VALUES ('" + user.getUsername() + "', '" + user.getPassword() + "')";
        return template.update(sql);
    }

    public int parameterizedSaveUser(User user) {
        String sql = "INSERT INTO users (username, password) VALUES (?, ?)";
        return template.update(
                sql,
                user.getUsername(),
                user.getPassword()
        );
    }

}
