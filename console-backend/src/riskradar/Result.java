package riskradar;

import java.util.ArrayList;
import java.util.List;

/**
 * One student's marks in one subject, plus the calculated risk.
 *
 * Marking scheme
 *   THEORY : internal(50) = 0.3 * (I1 + I2) + 20   (20 = attendance 5 + assignment 15, assumed awarded)
 *            written exam is out of 100 (converted to 50), written pass mark = 30
 *            needed (of 100) = max(30, 2 * (50 - internal))
 *   TP     : same internal(50); external practical is out of 50
 *            needed (of 50)  = max(0, 50 - internal)
 *   LAB    : model practical (25) + end-sem practical (25); pass total = 25/50
 *            needed (of 25)  = max(0, 25 - model)
 *
 * risk % = needed / external maximum * 100
 *   <= 40 LOW, <= 50 MEDIUM, otherwise HIGH.
 *   Safety rule: if either internal is below 25, LOW is raised to MEDIUM.
 *
 * This is the same formula the website uses, so both always agree.
 */
public class Result {
    public static final int LOW_MAX = 40;
    public static final int MED_MAX = 50;

    // inputs
    public String regNo;
    public String subjectCode;
    public String subjectName;
    public String type;            // THEORY, TP or LAB
    public double internal1;       // out of 50
    public double internal2;       // out of 50
    public double model;           // out of 25 (LAB only)
    public double attendance;      // percent

    // calculated by calc()
    public double internalTotal;   // out of 50 (25 for LAB)
    public int needed;             // marks needed in the external exam
    public int outOf;              // external maximum: 100, 50 or 25
    public int score;              // needed as a percentage of outOf
    public String level;           // LOW, MEDIUM or HIGH
    public boolean weakInternal;   // an internal below 25

    public void calc() {
        double pct;
        weakInternal = false;
        if ("LAB".equals(type)) {
            outOf = 25;
            internalTotal = model;
            needed = ceil(Math.max(0, 25 - model));
            pct = needed / 25.0 * 100;
        } else {
            internalTotal = 0.3 * (internal1 + internal2) + 20;
            weakInternal = internal1 < 25 || internal2 < 25;
            if ("THEORY".equals(type)) {
                outOf = 100;
                needed = ceil(Math.max(30, 2 * (50 - internalTotal)));
                pct = needed;
            } else {
                outOf = 50;
                needed = ceil(Math.max(0, 50 - internalTotal));
                pct = needed / 50.0 * 100;
            }
        }
        score = (int) Math.floor(pct + 0.5);
        level = score <= LOW_MAX ? "LOW" : score <= MED_MAX ? "MEDIUM" : "HIGH";
        if (weakInternal && "LOW".equals(level)) {
            level = "MEDIUM";
        }
    }

    /** Ceiling with a tiny tolerance so 30.000000000000004 does not become 31. */
    private static int ceil(double v) {
        return (int) Math.ceil(v - 1e-9);
    }

    /** Early-warning suggestions shown to the student. */
    public List<String> advice() {
        List<String> tips = new ArrayList<String>();
        if ("LAB".equals(type)) {
            tips.add("You need " + needed + "/25 in the end-sem practical to reach the 25/50 pass mark.");
        } else if ("TP".equals(type)) {
            tips.add("You need " + needed + "/50 in the external practical to reach 50/100 overall.");
        } else {
            tips.add("You need " + needed + "/100 in the written exam (it is converted to 50). Written pass mark is 30.");
            if (needed == 30) {
                tips.add("Your internals are strong: just clear the 30-mark written minimum safely.");
            }
        }
        if (!"LAB".equals(type)) {
            if (internal1 < 25) tips.add("Internal 1 is below the pass mark of 25. Revise those units first.");
            if (internal2 < 25) tips.add("Internal 2 is below the pass mark of 25. Revise those units first.");
        }
        if (attendance < 75) {
            tips.add("Attendance is below 75%. Attend every class to avoid shortage problems.");
        }
        if ("HIGH".equals(level)) {
            tips.add("High risk. Meet your faculty and mentor now and solve past year papers daily.");
        }
        if ("LOW".equals(level) && !weakInternal) {
            tips.add("You are on track. Keep the consistency going.");
        }
        return tips;
    }
}
