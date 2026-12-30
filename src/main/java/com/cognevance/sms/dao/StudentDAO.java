package com.cognevance.sms.dao;

import com.cognevance.sms.model.Student;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class StudentDAO {

    private final JdbcTemplate jdbcTemplate;

    public StudentDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // RowMapper
    private final RowMapper<Student> rowMapper = new RowMapper<Student>() {

        @Override
        public Student mapRow(ResultSet rs, int rowNum)
                throws SQLException {

            Student student = new Student();

            student.setStudentId(rs.getInt("student_id"));
            student.setFirstName(rs.getString("first_name"));
            student.setLastName(rs.getString("last_name"));
            student.setEmail(rs.getString("email"));
            student.setPhone(rs.getString("phone"));
            student.setGender(rs.getString("gender"));

            java.sql.Date dob = rs.getDate("date_of_birth");

            student.setDateOfBirth(
                    dob != null ? dob.toLocalDate() : null
            );
            student.setCourse(rs.getString("course"));
            student.setAddress(rs.getString("address"));

            return student;
        }
    };

    // CREATE
    public int addStudent(Student student) {

        String sql = """
                INSERT INTO students
                (first_name, last_name, email, phone, gender,
                date_of_birth, course, address)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, student.getFirstName());
            ps.setString(2, student.getLastName());
            ps.setString(3, student.getEmail());
            ps.setString(4, student.getPhone());
            ps.setString(5, student.getGender());
            ps.setObject(6, student.getDateOfBirth());
            ps.setString(7, student.getCourse());
            ps.setString(8, student.getAddress());
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();

        return key != null ? key.intValue() : 0;
    }

    // READ ALL
    public List<Student> getAllStudents() {

        String sql = "SELECT * FROM students";

        return jdbcTemplate.query(sql, rowMapper);
    }

    // READ BY ID
    public Optional<Student> getStudentById(int id) {

        String sql = "SELECT * FROM students WHERE student_id = ?";

        return jdbcTemplate.query(sql, rowMapper, id)
                .stream()
                .findFirst();
    }

    public boolean emailExists(String email) {

        String sql = "SELECT COUNT(*) FROM students WHERE email = ?";

        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, email);

        return count != null && count > 0;
    }

    public boolean emailExistsForOtherStudent(String email, int studentId) {

        String sql = "SELECT COUNT(*) FROM students WHERE email = ? AND student_id <> ?";

        Integer count = jdbcTemplate.queryForObject(
                sql, Integer.class, email, studentId
        );

        return count != null && count > 0;
    }

    // UPDATE
    public int updateStudent(int id, Student student) {

        String sql = """
                UPDATE students
                SET first_name = ?,
                    last_name = ?,
                    email = ?,
                    phone = ?,
                    gender = ?,
                    date_of_birth = ?,
                    course = ?,
                    address = ?
                WHERE student_id = ?
                """;

        return jdbcTemplate.update(
                sql,
                student.getFirstName(),
                student.getLastName(),
                student.getEmail(),
                student.getPhone(),
                student.getGender(),
                student.getDateOfBirth(),
                student.getCourse(),
                student.getAddress(),
                id
        );
    }

    // DELETE
    public int deleteStudent(int id) {

        String sql = "DELETE FROM students WHERE student_id = ?";

        return jdbcTemplate.update(sql, id);
    }
}
