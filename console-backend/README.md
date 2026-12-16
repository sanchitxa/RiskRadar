# RiskRadar: console backend (Java + JDBC + MySQL)

A console based Smart Backlog Risk Predictor. Students sign up or log in, enter internal marks for a subject, and get
the exam score they need, a risk level (Low, Medium, High) and suggestions. They can also open past year papers.
Everything is stored in MySQL through JDBC.

## Folder

```
console-backend/
  sql/schema.sql        tables
  sql/data.sql          sample data (8 students, 7 subjects, 56 results, 19 papers)
  src/riskradar/        Java code
  lib/                  put the MySQL Connector/J jar here
  run.sh, run.bat       compile and run
```

| File | What it does |
|---|---|
| `Main.java` | Starts the app and tests the JDBC connection |
| `ConsoleApp.java` | All the menus |
| `DBConnection.java` | **JDBC connection** (`DriverManager.getConnection`) |
| `StudentDAO.java`, `ResultDAO.java`, `SubjectDAO.java`, `PaperDAO.java` | **JDBC queries** (`PreparedStatement`, `ResultSet`) |
| `Result.java` | The marking scheme and risk formula, plus suggestions |
| `PaperIndex.java` | **Data structure 1: `HashMap<String, List<Paper>>`**, papers by subject code |
| `RecentStack.java` | **Data structure 2: stack (`ArrayDeque`)**, recently opened papers |
| `ResultDAO.myResults()` | Also returns a `LinkedHashMap<String, Result>` of one student's subjects |
| `WebsiteExporter.java` | Writes `papers-data.js` for the website |

## Set up (about 10 minutes)

1. Install MySQL and a JDK (Java 8 or newer).
2. In MySQL run `sql/schema.sql`, then `sql/data.sql`.
   (Command line: `mysql -u root -p < sql/schema.sql` then `mysql -u root -p < sql/data.sql`.)
3. Download **MySQL Connector/J** (the "Platform Independent" zip from dev.mysql.com/downloads/connector/j) and copy
   `mysql-connector-j-*.jar` into `lib/`.
4. Give the program your database password. Either edit `PASS` in `DBConnection.java`, or set it once in the terminal:
   - Linux / macOS: `export RR_DB_PASS=yourpassword`
   - Windows: `set RR_DB_PASS=yourpassword`
   (Also available: `RR_DB_URL`, `RR_DB_USER`.)
5. Run `./run.sh` (Linux / macOS) or `run.bat` (Windows).

Demo login for every sample student: register number `21CS001` to `21CS008`, password `riskradar@123`.

## Demo mode and real passwords

By default **passwords are not checked** (demo mode). Typing any password logs you in, and an unknown register number
creates a profile. When you want real checking, start with `RR_DEMO_AUTH=false`
(`export RR_DEMO_AUTH=false` or `set RR_DEMO_AUTH=false`). Passwords are stored as SHA-256 hashes.

## Menu

```
Log in / Sign up / Exit
  1. Predict my risk for a subject     (saved to the database; saving again updates the same row)
  2. View my results
  3. Browse past papers                (opens the PDF or link, and prints the link for the website)
  4. Recently opened papers            (the stack)
  5. Export paper links for the website  (writes papers-data.js)
  6. Log out
```

A student can only ever read their own marks: every query on the performance table filters by the logged-in register number.

## Links for the website

The website (`index.html`) reads its past-paper links from **`papers-data.js`**. A ready-made copy is in the website
folder. To refresh it after changing the database, run the app and choose **5. Export paper links for the website**
(it writes to the folder in `RR_SITE_DIR`, default `..`). Keep `papers-data.js` next to `index.html`.

Put the PDF files in a `papers/` folder next to `index.html`, named exactly as below. The links in use:

| Code | Subject | Year | Link |
|---|---|---|---|
| CS3401 | Data Structures | 2025 | `papers/CS3401_2025.pdf` |
| CS3401 | Data Structures | 2024 | `papers/CS3401_2024.pdf` |
| CS3401 | Data Structures | 2023 | `papers/CS3401_2023.pdf` |
| CS3401 | Data Structures | 2022 | `papers/CS3401_2022.pdf` |
| CS3401 | Data Structures | 2021 | `papers/CS3401_2021.pdf` |
| CS3402 | Database Management Systems | 2025 | `papers/CS3402_2025.pdf` |
| CS3402 | Database Management Systems | 2024 | `papers/CS3402_2024.pdf` |
| CS3402 | Database Management Systems | 2023 | `papers/CS3402_2023.pdf` |
| CS3402 | Database Management Systems | 2022 | `papers/CS3402_2022.pdf` |
| CS3403 | Operating Systems | 2025 | `papers/CS3403_2025.pdf` |
| CS3403 | Operating Systems | 2024 | `papers/CS3403_2024.pdf` |
| CS3403 | Operating Systems | 2023 | `papers/CS3403_2023.pdf` |
| MA3401 | Discrete Mathematics | 2025 | `papers/MA3401_2025.pdf` |
| MA3401 | Discrete Mathematics | 2024 | `papers/MA3401_2024.pdf` |
| MA3401 | Discrete Mathematics | 2023 | `papers/MA3401_2023.pdf` |
| MA3401 | Discrete Mathematics | 2022 | `papers/MA3401_2022.pdf` |
| CS3404 | Computer Networks | 2024 | `papers/CS3404_2024.pdf` |
| CS3404 | Computer Networks | 2023 | `papers/CS3404_2023.pdf` |
| CS3404 | Computer Networks | 2022 | `papers/CS3404_2022.pdf` |

**Using Google Drive or another website instead of local PDFs:** change the link in the database, then run option 5 again.

```sql
UPDATE past_paper SET file_path = 'https://drive.google.com/file/d/YOUR_FILE_ID/view'
WHERE subject_code = 'CS3401' AND exam_year = 2025;
```

**Adding a new paper:**

```sql
INSERT INTO past_paper (subject_code, exam_year, file_path) VALUES ('CS3403', 2022, 'papers/CS3403_2022.pdf');
```

Only `https://`, `http://` and `papers/...` links are accepted by the page.

## The risk formula

| Course type | Internal (out of 50) | Needed in the external exam |
|---|---|---|
| Theory | `0.3 * (I1 + I2) + 20` | `max(30, 2 * (50 - internal))` out of 100 |
| Theory + Practical | same | `max(0, 50 - internal)` out of 50 |
| Lab | model practical (out of 25) | `max(0, 25 - model)` out of 25 |

Risk % = needed / exam maximum * 100. Up to 40 is LOW, up to 50 is MEDIUM, above 50 is HIGH. If either internal is
below 25, LOW becomes MEDIUM. The website uses the same formula.

## Testing note

This was compiled and run end to end (sign up, login, predict, results, papers, export) against an H2 database in MySQL
mode, because MySQL itself could not be installed where this was built. The SQL uses ordinary MySQL syntax, but if you
see an error on your first run with real MySQL, send me the message and I will fix it.
