package restaurant;

/** One row of grouped statistics (e.g. one branch, one payment method) for chart display. */
public class StatRow {

    private final String label;
    private final double avg;
    private final double max;
    private final double min;

    public StatRow(String label, double avg, double max, double min) {
        this.label = label;
        this.avg = avg;
        this.max = max;
        this.min = min;
    }

    public String getLabel() { return label; }
    public double getAvg() { return avg; }
    public double getMax() { return max; }
    public double getMin() { return min; }
}
