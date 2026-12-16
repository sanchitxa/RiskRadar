package riskradar;

/** A subject. type is THEORY, TP (theory + practical) or LAB. */
public class Subject {
    public final String code;
    public final String name;
    public final String type;

    public Subject(String code, String name, String type) {
        this.code = code;
        this.name = name;
        this.type = type;
    }

    public String typeLabel() {
        if ("TP".equals(type)) return "Theory + Practical";
        if ("LAB".equals(type)) return "Lab";
        return "Theory";
    }
}
