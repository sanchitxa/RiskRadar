package riskradar;

import java.awt.Desktop;
import java.awt.GraphicsEnvironment;
import java.io.File;
import java.net.URI;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** The console menus. All database work goes through the DAO classes (JDBC). */
public class ConsoleApp {

    private final boolean demoAuth;       // true: passwords are NOT checked
    private final File siteDir;           // folder that holds index.html and papers/

    private final StudentDAO students = new StudentDAO();
    private final ResultDAO results = new ResultDAO();
    private final Map<String, Subject> subjects;
    private final PaperIndex papers;                       // HashMap of papers by subject
    private final RecentStack recent = new RecentStack(5); // stack of recently opened papers

    private Student current;                               // the logged-in student

    public ConsoleApp(boolean demoAuth, File siteDir) throws SQLException {
        this.demoAuth = demoAuth;
        this.siteDir = siteDir;
        this.subjects = new SubjectDAO().all();
        this.papers = new PaperIndex(new PaperDAO().all());
    }

    // ------------------------------------------------------------------ start menu

    public void run() {
        System.out.println("Loaded " + subjects.size() + " subjects and " + papers.total() + " past papers.");
        if (demoAuth) {
            System.out.println("[Demo mode] Passwords are not checked.");
        }
        while (true) {
            System.out.println();
            System.out.println("=== RiskRadar ===");
            System.out.println(" 1. Log in");
            System.out.println(" 2. Sign up");
            System.out.println(" 3. Exit");
            int choice = Input.integer("Choose: ", 1, 3);
            try {
                if (choice == 1) {
                    logIn();
                } else if (choice == 2) {
                    signUp(null);
                } else {
                    System.out.println("Goodbye!");
                    return;
                }
                if (current != null) {
                    studentMenu();
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    private void logIn() throws SQLException {
        String reg = Input.required("Register number: ").toUpperCase();
        String password = Input.line("Password: ");
        Student s = students.find(reg);
        if (demoAuth) {
            if (s == null) {
                System.out.println("No profile found for " + reg + ". Let's create one.");
                signUp(reg);
                return;
            }
        } else if (s == null || !students.checkPassword(reg, password)) {
            System.out.println("Wrong register number or password.");
            return;
        }
        current = s;
        System.out.println("Welcome back, " + s.name + "!");
    }

    private void signUp(String presetReg) throws SQLException {
        String name = Input.required("Full name: ");
        String reg = presetReg != null ? presetReg : Input.required("Register number: ").toUpperCase();

        Student existing = students.find(reg);
        if (existing != null) {
            if (demoAuth) {
                current = existing;
                System.out.println(reg + " already has a profile. Logged in as " + existing.name + ".");
            } else {
                System.out.println(reg + " is already registered. Please log in.");
            }
            return;
        }

        String dept = Input.line("Department [CSE]: ");
        if (dept.isEmpty()) {
            dept = "CSE";
        }
        int sem = Input.integer("Semester (1-8): ", 1, 8);
        String password = Input.line("Choose a password: ");
        if (!demoAuth && password.length() < 4) {
            System.out.println("Password must be at least 4 characters.");
            return;
        }

        Student s = new Student(reg, name, dept, sem);
        students.create(s);
        if (!password.isEmpty()) {
            students.setPassword(reg, password);
        }
        current = s;
        System.out.println("Profile created. Welcome, " + name + "!");
    }

    // ------------------------------------------------------------------ student menu

    private void studentMenu() {
        while (current != null) {
            System.out.println();
            System.out.println("--- " + current.name + " (" + current.regNo + ") ---");
            System.out.println(" 1. Predict my risk for a subject");
            System.out.println(" 2. View my results");
            System.out.println(" 3. Browse past papers");
            System.out.println(" 4. Recently opened papers");
            System.out.println(" 5. Export paper links for the website");
            System.out.println(" 6. Log out");
            int choice = Input.integer("Choose: ", 1, 6);
            try {
                switch (choice) {
                    case 1: predict(); break;
                    case 2: viewResults(); break;
                    case 3: browsePapers(); break;
                    case 4: showRecent(); break;
                    case 5: exportForWebsite(); break;
                    default:
                        current = null;
                        System.out.println("Logged out.");
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            } catch (java.io.IOException e) {
                System.out.println("File error: " + e.getMessage());
            }
        }
    }

    // ------------------------------------------------------------------ 1. predict

    private void predict() throws SQLException {
        Subject sub = chooseSubject(new ArrayList<Subject>(subjects.values()), "Pick a subject");
        if (sub == null) {
            return;
        }
        Result r = new Result();
        r.regNo = current.regNo;
        r.subjectCode = sub.code;
        r.subjectName = sub.name;
        r.type = sub.type;
        if ("LAB".equals(sub.type)) {
            r.model = Input.number("Model practical marks (0-25): ", 0, 25);
        } else {
            r.internal1 = Input.number("Internal 1 marks (0-50): ", 0, 50);
            r.internal2 = Input.number("Internal 2 marks (0-50): ", 0, 50);
        }
        r.attendance = Input.number("Attendance % (0-100): ", 0, 100);

        r.calc();
        results.save(r);

        System.out.println();
        System.out.println("---- " + sub.code + " " + sub.name + " (" + sub.typeLabel() + ") ----");
        System.out.printf("Internal total : %.1f / %d%n", r.internalTotal, "LAB".equals(r.type) ? 25 : 50);
        System.out.printf("Needed in exam : %d / %d  (%d%% of the exam)%n", r.needed, r.outOf, r.score);
        System.out.println("Risk level     : " + r.level);
        System.out.println("Suggestions:");
        for (String tip : r.advice()) {
            System.out.println("  - " + tip);
        }
        System.out.println("(Saved to your results.)");
    }

    // ------------------------------------------------------------------ 2. my results

    private void viewResults() throws SQLException {
        Map<String, Result> mine = results.myResults(current.regNo);
        if (mine.isEmpty()) {
            System.out.println("You have no saved results yet. Use option 1 first.");
            return;
        }
        int low = 0, medium = 0, high = 0;
        System.out.println();
        System.out.printf("%-8s %-30s %-19s %-10s %-12s %s%n", "Code", "Subject", "Type", "Internal", "Needed", "Level");
        System.out.println("-------------------------------------------------------------------------------------------");
        for (Result r : mine.values()) {
            Subject s = subjects.get(r.subjectCode);
            String type = s == null ? r.type : s.typeLabel();
            System.out.printf("%-8s %-30s %-19s %-10s %-12s %s%n", r.subjectCode, cut(r.subjectName, 30), type,
                    String.format("%.1f/%d", r.internalTotal, "LAB".equals(r.type) ? 25 : 50),
                    r.needed + "/" + r.outOf, r.level);
            if ("LOW".equals(r.level)) low++;
            else if ("MEDIUM".equals(r.level)) medium++;
            else high++;
        }
        System.out.println();
        System.out.println("Your summary: " + low + " low, " + medium + " medium, " + high + " high risk subjects.");
    }

    // ------------------------------------------------------------------ 3. past papers

    private void browsePapers() {
        List<Subject> withPapers = new ArrayList<Subject>();
        for (String code : papers.subjects()) {            // sorted subject codes from the HashMap
            Subject s = subjects.get(code);
            if (s != null) {
                withPapers.add(s);
            }
        }
        Subject sub = chooseSubject(withPapers, "Past papers: pick a subject");
        if (sub == null) {
            return;
        }
        List<Paper> list = papers.get(sub.code);           // O(1) HashMap lookup
        while (true) {
            System.out.println();
            System.out.println(sub.code + " " + sub.name + ": " + list.size() + " papers");
            for (int i = 0; i < list.size(); i++) {
                System.out.printf(" %d. %d   %s%n", i + 1, list.get(i).year, list.get(i).path);
            }
            System.out.println(" 0. Back");
            int pick = Input.integer("Open which paper? ", 0, list.size());
            if (pick == 0) {
                return;
            }
            openPaper(list.get(pick - 1));
        }
    }

    private void openPaper(Paper p) {
        recent.push(p);
        System.out.println("Link for the website: " + p.path);
        try {
            if (GraphicsEnvironment.isHeadless() || !Desktop.isDesktopSupported()) {
                System.out.println("(No desktop available here, so open the link above yourself.)");
            } else if (p.isLink()) {
                Desktop.getDesktop().browse(URI.create(p.path));
            } else {
                File f = new File(siteDir, p.path);
                if (f.exists()) {
                    Desktop.getDesktop().open(f);
                } else {
                    System.out.println("File not found yet: " + f.getPath() + "  (put the PDF there)");
                }
            }
        } catch (Exception e) {
            System.out.println("Could not open it automatically: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------ 4. recent

    private void showRecent() {
        if (recent.isEmpty()) {
            System.out.println("You have not opened any paper in this session.");
            return;
        }
        System.out.println("Recently opened (latest first):");
        for (Paper p : recent.items()) {
            Subject s = subjects.get(p.subjectCode);
            System.out.println("  " + p.subjectCode + " " + (s == null ? "" : s.name) + " " + p.year + "  " + p.path);
        }
    }

    // ------------------------------------------------------------------ 5. export for the website

    private void exportForWebsite() throws java.io.IOException {
        File out = WebsiteExporter.write(siteDir, subjects, papers);
        System.out.println("Written: " + out.getPath());
        System.out.println("Keep it next to index.html. The website reads the past-paper links from it.");
    }

    // ------------------------------------------------------------------ helpers

    /** Numbered list of subjects; returns null if the student picks 0. */
    private Subject chooseSubject(List<Subject> list, String title) {
        if (list.isEmpty()) {
            System.out.println("Nothing to choose from.");
            return null;
        }
        System.out.println();
        System.out.println(title + ":");
        for (int i = 0; i < list.size(); i++) {
            Subject s = list.get(i);
            System.out.printf(" %d. %s  %-30s %s%n", i + 1, s.code, s.name, s.typeLabel());
        }
        System.out.println(" 0. Back");
        int pick = Input.integer("Choose: ", 0, list.size());
        return pick == 0 ? null : list.get(pick - 1);
    }

    private static String cut(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 1) + "~";
    }
}
