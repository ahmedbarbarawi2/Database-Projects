package restaurant;

/** Aggregated top-level numbers shown as KPI cards at the top of the Charts dashboard. */
public class KpiSummary {

    private final int totalOrders;
    private final double totalRevenue;
    private final int totalCustomers;
    private final int totalEmployees;
    private final int totalBranches;
    private final double avgOrderValue;

    public KpiSummary(int totalOrders, double totalRevenue, int totalCustomers,
                       int totalEmployees, int totalBranches, double avgOrderValue) {
        this.totalOrders = totalOrders;
        this.totalRevenue = totalRevenue;
        this.totalCustomers = totalCustomers;
        this.totalEmployees = totalEmployees;
        this.totalBranches = totalBranches;
        this.avgOrderValue = avgOrderValue;
    }

    public int getTotalOrders() { return totalOrders; }
    public double getTotalRevenue() { return totalRevenue; }
    public int getTotalCustomers() { return totalCustomers; }
    public int getTotalEmployees() { return totalEmployees; }
    public int getTotalBranches() { return totalBranches; }
    public double getAvgOrderValue() { return avgOrderValue; }
}
