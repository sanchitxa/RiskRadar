package riskradar;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** JDBC access to the student and users tables. */
public class StudentDAO {

    /** Returns the student, or null if the register number is not registered. */
    public Student find(String regNo) throws SQLException {
        String sql = "SELECT name, department, semester FROM student WHERE reg_no = ?";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, regNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Student(regNo, rs.getString("name"), rs.getString("department"), rs.getInt("semester"));
            }
        }
    }

    public void create(Student s) throws SQLException {
        String sql = "INSERT INTO student (reg_no, name, department, semester) VALUES (?,?,?,?) "
                   + "ON DUPLICATE KEY UPDATE name = VALUES(name), department = VALUES(department), semester = VALUES(semester)";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.regNo);
            ps.setString(2, s.name);
            ps.setString(3, s.department);
            ps.setInt(4, s.semester);
            ps.executeUpdate();
        }
    }

    public void setPassword(String regNo, String password) throws SQLException {
        String sql = "INSERT INTO users (reg_no, password_hash) VALUES (?,?) "
                   + "ON DUPLICATE KEY UPDATE password_hash = VALUES(password_hash)";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, regNo);
            ps.setString(2, Hash.sha256(password));
            ps.executeUpdate();
        }
    }

    public boolean checkPassword(String regNo, String password) throws SQLException {
        String sql = "SELECT password_hash FROM users WHERE reg_no = ?";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, regNo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getString(1).equals(Hash.sha256(password));
            }
        }
    }
}
