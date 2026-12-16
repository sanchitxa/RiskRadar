package riskradar;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * JDBC access to the performance table.
 * Every query is filtered by the logged-in student's register number,
 * so a student can never read another student's marks.
 */
public class ResultDAO {

    /** Saves a calculated result. Saving the same subject again updates the row. */
    public void save(Result r) throws SQLException {
        String sql = "INSERT INTO performance (reg_no, subject_code, internal1, internal2, model_practical, attendance, "
                   + "internal_total, needed_in_exam, risk_score, risk_level) VALUES (?,?,?,?,?,?,?,?,?,?) "
                   + "ON DUPLICATE KEY UPDATE internal1 = VALUES(internal1), internal2 = VALUES(internal2), "
                   + "model_practical = VALUES(model_practical), attendance = VALUES(attendance), "
                   + "internal_total = VALUES(internal_total), needed_in_exam = VALUES(needed_in_exam), "
                   + "risk_score = VALUES(risk_score), risk_level = VALUES(risk_level)";
        boolean lab = "LAB".equals(r.type);
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, r.regNo);
            ps.setString(2, r.subjectCode);
            if (lab) {
                ps.setNull(3, Types.DECIMAL);
                ps.setNull(4, Types.DECIMAL);
                ps.setDouble(5, r.model);
            } else {
                ps.setDouble(3, r.internal1);
                ps.setDouble(4, r.internal2);
                ps.setNull(5, Types.DECIMAL);
            }
            ps.setDouble(6, r.attendance);
            ps.setDouble(7, r.internalTotal);
            ps.setInt(8, r.needed);
            ps.setInt(9, r.score);
            ps.setString(10, r.level);
            ps.executeUpdate();
        }
    }

    /**
     * DATA STRUCTURE: a map from subject code to the student's result in it
     * (LinkedHashMap, a hash table that remembers the order the rows came in).
     * Only the given student's rows are loaded.
     */
    public Map<String, Result> myResults(String regNo) throws SQLException {
        Map<String, Result> map = new LinkedHashMap<String, Result>();
        String sql = "SELECT p.subject_code, sb.subject_name, sb.course_type, p.internal1, p.internal2, "
                   + "p.model_practical, p.attendance "
                   + "FROM performance p JOIN subject sb ON sb.subject_code = p.subject_code "
                   + "WHERE p.reg_no = ? ORDER BY p.subject_code";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, regNo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Result r = new Result();
                    r.regNo = regNo;
                    r.subjectCode = rs.getString("subject_code");
                    r.subjectName = rs.getString("subject_name");
                    r.type = rs.getString("course_type");
                    r.internal1 = rs.getDouble("internal1");        // NULL becomes 0
                    r.internal2 = rs.getDouble("internal2");
                    r.model = rs.getDouble("model_practical");
                    r.attendance = rs.getDouble("attendance");
                    r.calc();                                       // recalculated, so it always matches the formula
                    map.put(r.subjectCode, r);
                }
            }
        }
        return map;
    }
}
