package riskradar;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** JDBC access to the past_paper table. */
public class PaperDAO {

    /** Every paper, newest year first within each subject. */
    public List<Paper> all() throws SQLException {
        List<Paper> list = new ArrayList<Paper>();
        String sql = "SELECT subject_code, exam_year, file_path FROM past_paper ORDER BY subject_code, exam_year DESC";
        try (Connection c = DBConnection.get(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Paper(rs.getString(1), rs.getInt(2), rs.getString(3)));
            }
        }
        return list;
    }
}
