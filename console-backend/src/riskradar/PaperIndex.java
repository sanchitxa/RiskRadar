package riskradar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * DATA STRUCTURE #1: HashMap&lt;subject code, list of papers&gt;.
 *
 * The papers are read from the database once and kept in this hash table,
 * so finding all papers of a subject is an O(1) lookup instead of a new query.
 */
public class PaperIndex {

    private final Map<String, List<Paper>> byCode = new HashMap<String, List<Paper>>();
    private int total;

    public PaperIndex(List<Paper> papers) {
        for (Paper p : papers) {
            List<Paper> list = byCode.get(p.subjectCode);
            if (list == null) {
                list = new ArrayList<Paper>();
                byCode.put(p.subjectCode, list);
            }
            list.add(p);
            total++;
        }
    }

    public List<Paper> get(String subjectCode) {
        List<Paper> list = byCode.get(subjectCode);
        return list == null ? Collections.<Paper>emptyList() : list;
    }

    /** Subject codes that have at least one paper, sorted. */
    public Set<String> subjects() {
        return new TreeSet<String>(byCode.keySet());
    }

    public int total() {
        return total;
    }
}
