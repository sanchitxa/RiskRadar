package riskradar;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;

/** JDBC access to the subject table. */
public class SubjectDAO {

    /** Subject code to subject, in code order. */
    public Map<String, Subject> all() throws SQLException {
        Map<String, Subject> map = new LinkedHashMap<String, Subject>();
        String sql = "SELECT subject_code, subject_name, course_type FROM subject ORDER BY subject_code";
        try (Connection c = DBConnection.get(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Subject s = new Subject(rs.getString(1), rs.getString(2), rs.getString(3));
                map.put(s.code, s);
            }
        }
        return map;
    }
}
