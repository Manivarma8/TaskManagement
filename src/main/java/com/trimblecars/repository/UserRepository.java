package com.trimblecars.repository;

import java.util.List;
import java.util.Optional;


import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.trimblecars.entity.User;

//repository/UserRepository.java
@Repository
public class UserRepository {
 private final JdbcTemplate jdbc;

 public UserRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

 private final RowMapper<User> userRowMapper = (rs, rowNum) -> {
     User u = new User();
     u.setId(rs.getInt("id"));
     u.setName(rs.getString("name"));
     u.setEmail(rs.getString("email"));
     u.setDepartment(rs.getString("department"));
     return u;
 };

 public User save(User user) {
     String sql = "INSERT INTO users(name,email,department) VALUES (?, ?, ?) RETURNING id";
     Integer id = jdbc.queryForObject(sql, Integer.class, user.getName(), user.getEmail(), user.getDepartment());
     user.setId(id);
     return user;
 }

 public Optional<User> findById(int id) {
     try {
         return Optional.of(jdbc.queryForObject("SELECT * FROM users WHERE id = ?", userRowMapper, id));
     } catch (EmptyResultDataAccessException ex) {
         return Optional.empty();
     }
 }

 public List<User> findAll() {
     return jdbc.query("SELECT * FROM users", userRowMapper);
 }

 public int update(User user) {
     return jdbc.update("UPDATE users SET name=?, email=?, department=? WHERE id=?",
             user.getName(), user.getEmail(), user.getDepartment(), user.getId());
 }

 public int delete(int id) {
     return jdbc.update("DELETE FROM users WHERE id=?", id);
 }

 public Optional<User> findByEmail(String email) {
     try {
         return Optional.of(jdbc.queryForObject("SELECT * FROM users WHERE email = ?", userRowMapper, email));
     } catch (EmptyResultDataAccessException e) { return Optional.empty(); }
 }
}
