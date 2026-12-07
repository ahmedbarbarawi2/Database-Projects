package restaurant;

/** A generic (label, value) pair used for pie charts, top-N bar charts, and trend lines. */
public class NameValueRow {

    private final String name;
    private final double value;

    public NameValueRow(String name, double value) {
        this.name = name;
        this.value = value;
    }

    public String getName() { return name; }
    public double getValue() { return value; }
}
