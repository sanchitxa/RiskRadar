package riskradar;

/** One past year question paper. path is a relative file path or a full https link. */
public class Paper {
    public final String subjectCode;
    public final int year;
    public final String path;

    public Paper(String subjectCode, int year, String path) {
        this.subjectCode = subjectCode;
        this.year = year;
        this.path = path;
    }

    public boolean isLink() {
        return path.startsWith("http://") || path.startsWith("https://");
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Paper && ((Paper) o).path.equals(path);
    }

    @Override
    public int hashCode() {
        return path.hashCode();
    }
}
