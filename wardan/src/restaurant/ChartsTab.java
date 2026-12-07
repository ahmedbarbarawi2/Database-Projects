package restaurant;

import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Base64;
import java.util.List;

/**
 * "Wardan Insights" dashboard tab.
 *
 * Clean light theme, bold accent colors, KPI summary cards, and six charts built
 * directly from the project's reporting queries (StatsDAO).
 */
public class ChartsTab extends Tab {

    private final StatsDAO statsDAO = new StatsDAO();

    // ---- Brand palette: clean light background, bold saturated accents ----
    private static final String BG_PAGE        = "#F4F6FB";
    private static final String BG_CARD         = "#FFFFFF";
    private static final String BORDER_SOFT     = "#E6E9F2";
    private static final String TEXT_PRIMARY    = "#1B1F3B";
    private static final String TEXT_SECONDARY  = "#6B7280";

    private static final String ACCENT_INDIGO   = "#5B5FEF"; // primary
    private static final String ACCENT_AMBER    = "#FFB020"; // secondary
    private static final String ACCENT_CORAL    = "#FF5A5F"; // tertiary
    private static final String ACCENT_TEAL     = "#16C2A3";
    private static final String ACCENT_VIOLET   = "#9B5DE5";
    private static final String ACCENT_BLUE     = "#3DA9FC";

    // Series order in grouped charts is always Avg, Max, Min -> mapped to these 3 colors.
    private static final String CHART_CSS =
            ".chart { -fx-padding: 10px; } " +
            ".axis { -fx-tick-label-fill: " + TEXT_SECONDARY + "; -fx-font-size: 11px; } " +
            ".axis-label { -fx-text-fill: " + TEXT_PRIMARY + "; } " +
            ".chart-title { -fx-text-fill: " + TEXT_PRIMARY + "; -fx-font-size: 14px; -fx-font-weight: bold; } " +
            ".chart-legend { -fx-background-color: transparent; } " +
            ".chart-legend-item { -fx-text-fill: " + TEXT_SECONDARY + "; -fx-font-size: 12px; } " +
            ".chart-plot-background { -fx-background-color: transparent; } " +
            ".chart-vertical-grid-lines { -fx-stroke: " + BORDER_SOFT + "; } " +
            ".chart-horizontal-grid-lines { -fx-stroke: " + BORDER_SOFT + "; } " +
            ".chart-alternative-row-fill { -fx-fill: transparent; -fx-stroke: transparent; } " +
            ".default-color0.chart-bar { -fx-bar-fill: " + ACCENT_INDIGO + "; } " +
            ".default-color1.chart-bar { -fx-bar-fill: " + ACCENT_AMBER + "; } " +
            ".default-color2.chart-bar { -fx-bar-fill: " + ACCENT_CORAL + "; } " +
            ".default-color0.chart-legend-item-symbol { -fx-background-color: " + ACCENT_INDIGO + "; -fx-background-radius: 4px; } " +
            ".default-color1.chart-legend-item-symbol { -fx-background-color: " + ACCENT_AMBER + "; -fx-background-radius: 4px; } " +
            ".default-color2.chart-legend-item-symbol { -fx-background-color: " + ACCENT_CORAL + "; -fx-background-radius: 4px; } " +
            ".default-color0.chart-series-line { -fx-stroke: " + ACCENT_INDIGO + "; -fx-stroke-width: 3px; } " +
            ".default-color0.chart-line-symbol { -fx-background-color: " + ACCENT_INDIGO + ", white; -fx-background-radius: 6px; -fx-padding: 5px; } " +
            ".bar-chart .chart-bar { -fx-bar-fill: " + ACCENT_TEAL + "; -fx-background-radius: 4px 4px 0 0; } " +
            ".pie-legend-symbol { -fx-background-radius: 4px; }";

    private static final String CHART_STYLESHEET =
            "data:text/css;base64," + Base64.getEncoder()
                    .encodeToString(CHART_CSS.getBytes(StandardCharsets.UTF_8));

    // Distinct palette cycled through for single-series / pie charts
    private static final String[] PALETTE = {
            ACCENT_INDIGO, ACCENT_AMBER, ACCENT_CORAL, ACCENT_TEAL, ACCENT_VIOLET, ACCENT_BLUE
    };

    private final VBox kpiRow = new VBox();
    private final FlowPane kpiCards = new FlowPane(16, 16);
    private final VBox chartsBox = new VBox(28);
    private final Label statusLabel = new Label();

    public ChartsTab() {
        super("📊 Charts");
        setClosable(false);
        buildUI();
        loadAll();
    }

    // =================================================================
    // UI scaffolding
    // =================================================================

    private void buildUI() {
        Label heading = new Label("Wardan Insights");
        heading.setFont(Font.font("System", FontWeight.BOLD, 24));
        heading.setStyle("-fx-text-fill: " + TEXT_PRIMARY + ";");

        Label subheading = new Label("Live statistics across branches, payments, and the menu");
        subheading.setStyle("-fx-text-fill: " + TEXT_SECONDARY + "; -fx-font-size: 13px;");

        VBox titleBlock = new VBox(2, heading, subheading);

        Button refreshBtn = new Button("⟳  Refresh");
        styleAccentButton(refreshBtn);
        refreshBtn.setOnAction(e -> loadAll());

        statusLabel.setStyle("-fx-text-fill: " + TEXT_SECONDARY + "; -fx-font-size: 11px;");

        VBox refreshBlock = new VBox(4, refreshBtn, statusLabel);
        refreshBlock.setAlignment(Pos.CENTER_RIGHT);

        HBox topBar = new HBox(titleBlock, spacer(), refreshBlock);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(22, 26, 18, 26));

        kpiCards.setPadding(new Insets(0, 26, 8, 26));
        kpiRow.getChildren().add(kpiCards);

        chartsBox.setPadding(new Insets(8, 26, 30, 26));

        VBox content = new VBox(topBar, kpiRow, chartsBox);
        content.setStyle("-fx-background-color: " + BG_PAGE + ";");

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: " + BG_PAGE + "; -fx-background-color: " + BG_PAGE + ";");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + BG_PAGE + ";");
        root.setCenter(scrollPane);

        setContent(root);
    }

    private Region spacer() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }

    private void styleAccentButton(Button b) {
        b.setStyle(
                "-fx-background-color: " + ACCENT_INDIGO + "; " +
                "-fx-text-fill: white; " +
                "-fx-font-weight: bold; " +
                "-fx-background-radius: 8px; " +
                "-fx-padding: 8 18 8 18; " +
                "-fx-cursor: hand;"
        );
        b.setOnMouseEntered(e -> b.setStyle(
                "-fx-background-color: #4A4ED9; -fx-text-fill: white; -fx-font-weight: bold; " +
                "-fx-background-radius: 8px; -fx-padding: 8 18 8 18; -fx-cursor: hand;"));
        b.setOnMouseExited(e -> b.setStyle(
                "-fx-background-color: " + ACCENT_INDIGO + "; -fx-text-fill: white; -fx-font-weight: bold; " +
                "-fx-background-radius: 8px; -fx-padding: 8 18 8 18; -fx-cursor: hand;"));
    }

    // =================================================================
    // Data loading
    // =================================================================

    private void loadAll() {
        kpiCards.getChildren().clear();
        chartsBox.getChildren().clear();
        try {
            loadKpis();

            chartsBox.getChildren().add(sectionHeader("Branch & Operations"));
            HBox row1 = new HBox(20,
                    cardWrap(buildGroupedBarChart("Employee Salary by Branch", "Salary (₪)",
                            statsDAO.getSalaryStatsByBranch())),
                    cardWrap(buildGroupedBarChart("Order Total by Branch", "Total (₪)",
                            statsDAO.getOrderTotalStatsByBranch()))
            );
            equalWidthRow(row1);
            chartsBox.getChildren().add(row1);

            chartsBox.getChildren().add(sectionHeader("Payments & Revenue"));
            HBox row2 = new HBox(20,
                    cardWrap(buildGroupedBarChart("Payment Amount by Method", "Amount (₪)",
                            statsDAO.getPaymentStatsByMethod())),
                    cardWrap(buildLineChart("Daily Revenue Trend", "Revenue (₪)",
                            statsDAO.getDailyRevenueTrend()))
            );
            equalWidthRow(row2);
            chartsBox.getChildren().add(row2);

            chartsBox.getChildren().add(sectionHeader("Menu Performance"));
            HBox row3 = new HBox(20,
                    cardWrap(buildPieChart("Quantity Sold by Category",
                            statsDAO.getQuantitySoldByCategory())),
                    cardWrap(buildHorizontalTopItemsChart("Top-Selling Items", "Units Sold",
                            statsDAO.getTopSellingItems(6)))
            );
            equalWidthRow(row3);
            chartsBox.getChildren().add(row3);

            chartsBox.getChildren().add(sectionHeader("Orders by Branch"));
            chartsBox.getChildren().add(cardWrap(buildSingleSeriesBarChart(
                    "Order Count by Branch", "Orders",
                    statsDAO.getOrderCountByBranch())));

            statusLabel.setText("Last updated just now");
        } catch (SQLException e) {
            AlertHelper.showError("Connection Error", "Failed to load chart data:\n" + e.getMessage());
            statusLabel.setText("Failed to refresh — showing last known data");
        }
    }

    private void equalWidthRow(HBox row) {
        for (var node : row.getChildren()) {
            HBox.setHgrow(node, Priority.ALWAYS);
            if (node instanceof Region region) {
                region.setMaxWidth(Double.MAX_VALUE);
            }
        }
    }

    // =================================================================
    // KPI cards
    // =================================================================

    private void loadKpis() throws SQLException {
        KpiSummary k = statsDAO.getKpiSummary();
        kpiCards.getChildren().addAll(
                kpiCard("Total Orders", String.valueOf(k.getTotalOrders()), "📦", ACCENT_INDIGO),
                kpiCard("Total Revenue", money(k.getTotalRevenue()), "💰", ACCENT_TEAL),
                kpiCard("Avg Order Value", money(k.getAvgOrderValue()), "📈", ACCENT_AMBER),
                kpiCard("Customers", String.valueOf(k.getTotalCustomers()), "🧑‍🤝‍🧑", ACCENT_VIOLET),
                kpiCard("Employees", String.valueOf(k.getTotalEmployees()), "🧑‍🍳", ACCENT_CORAL),
                kpiCard("Branches", String.valueOf(k.getTotalBranches()), "🏬", ACCENT_BLUE)
        );
    }

    private String money(double v) {
        return String.format("₪%,.2f", v);
    }

    private VBox kpiCard(String label, String value, String emoji, String accentColor) {
        Label emojiLabel = new Label(emoji);
        emojiLabel.setStyle("-fx-font-size: 20px;");

        Circle accentDot = new Circle(5, Color.web(accentColor));

        HBox topRow = new HBox(8, emojiLabel, spacer(), accentDot);
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("System", FontWeight.BOLD, 22));
        valueLabel.setStyle("-fx-text-fill: " + TEXT_PRIMARY + ";");

        Label captionLabel = new Label(label);
        captionLabel.setStyle("-fx-text-fill: " + TEXT_SECONDARY + "; -fx-font-size: 12px; -fx-font-weight: 600;");

        VBox card = new VBox(8, topRow, valueLabel, captionLabel);
        card.setPadding(new Insets(16, 18, 16, 18));
        card.setPrefWidth(180);
        card.setStyle(
                "-fx-background-color: " + BG_CARD + "; " +
                "-fx-background-radius: 14px; " +
                "-fx-border-radius: 14px; " +
                "-fx-border-color: " + BORDER_SOFT + "; " +
                "-fx-border-width: 1px; " +
                "-fx-effect: dropshadow(gaussian, rgba(27,31,59,0.06), 10, 0, 0, 3);"
        );
        return card;
    }

    // =================================================================
    // Section header
    // =================================================================

    private Label sectionHeader(String text) {
        Label l = new Label(text);
        l.setFont(Font.font("System", FontWeight.BOLD, 15));
        l.setStyle("-fx-text-fill: " + TEXT_PRIMARY + "; -fx-padding: 6 0 0 2;");
        return l;
    }

    // =================================================================
    // Card wrapper (white rounded panel behind every chart)
    // =================================================================

    private VBox cardWrap(VBox chartContent) {
        chartContent.setPadding(new Insets(16));
        chartContent.setStyle(
                "-fx-background-color: " + BG_CARD + "; " +
                "-fx-background-radius: 16px; " +
                "-fx-border-radius: 16px; " +
                "-fx-border-color: " + BORDER_SOFT + "; " +
                "-fx-border-width: 1px; " +
                "-fx-effect: dropshadow(gaussian, rgba(27,31,59,0.07), 14, 0, 0, 4);"
        );
        return chartContent;
    }

    // =================================================================
    // Chart builders
    // =================================================================

    /** Grouped Avg/Max/Min bar chart — used for salary, payment, and order-total stats. */
    private VBox buildGroupedBarChart(String title, String yLabel, ObservableList<StatRow> rows) {
        Label titleLabel = sectionTitle(title);

        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel(yLabel);

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setPrefHeight(280);
        chart.setAnimated(false);
        chart.setLegendVisible(true);
        chart.getStylesheets().add(CHART_STYLESHEET);

        XYChart.Series<String, Number> avgSeries = new XYChart.Series<>();
        avgSeries.setName("Avg");
        XYChart.Series<String, Number> maxSeries = new XYChart.Series<>();
        maxSeries.setName("Max");
        XYChart.Series<String, Number> minSeries = new XYChart.Series<>();
        minSeries.setName("Min");

        for (StatRow r : rows) {
            avgSeries.getData().add(new XYChart.Data<>(r.getLabel(), r.getAvg()));
            maxSeries.getData().add(new XYChart.Data<>(r.getLabel(), r.getMax()));
            minSeries.getData().add(new XYChart.Data<>(r.getLabel(), r.getMin()));
        }

        chart.getData().addAll(avgSeries, maxSeries, minSeries);

        return new VBox(10, titleLabel, chart);
    }

    /** Simple single-series bar chart (e.g. order count by branch). */
    private VBox buildSingleSeriesBarChart(String title, String yLabel, ObservableList<NameValueRow> rows) {
        Label titleLabel = sectionTitle(title);

        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel(yLabel);

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setPrefHeight(260);
        chart.setAnimated(false);
        chart.setLegendVisible(false);
        chart.getStyleClass().add("bar-chart");
        chart.getStylesheets().add(CHART_STYLESHEET);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (NameValueRow r : rows) {
            series.getData().add(new XYChart.Data<>(r.getName(), r.getValue()));
        }
        chart.getData().add(series);

        return new VBox(10, titleLabel, chart);
    }

    /** Horizontal-style top-N items chart (uses a standard BarChart, sorted descending). */
    private VBox buildHorizontalTopItemsChart(String title, String yLabel, ObservableList<NameValueRow> rows) {
        Label titleLabel = sectionTitle(title);

        CategoryAxis yAxis = new CategoryAxis();
        NumberAxis xAxis = new NumberAxis();
        xAxis.setLabel(yLabel);

        BarChart<Number, String> chart = new BarChart<>(xAxis, yAxis);
        chart.setPrefHeight(280);
        chart.setAnimated(false);
        chart.setLegendVisible(false);
        chart.getStylesheets().add(CHART_STYLESHEET);

        XYChart.Series<Number, String> series = new XYChart.Series<>();
        // reverse so the largest value renders at the top
        List<NameValueRow> reversed = rows.sorted((a, b) -> Double.compare(a.getValue(), b.getValue()));
        for (NameValueRow r : reversed) {
            series.getData().add(new XYChart.Data<>(r.getValue(), r.getName()));
        }
        chart.getData().add(series);

        VBox box = new VBox(10, titleLabel, chart);
        // colorize bars individually once rendered
        chart.getData().forEach(s -> {
            int i = 0;
            for (XYChart.Data<Number, String> d : s.getData()) {
                String color = PALETTE[i % PALETTE.length];
                if (d.getNode() != null) {
                    d.getNode().setStyle("-fx-bar-fill: " + color + "; -fx-background-radius: 0 4 4 0;");
                } else {
                    d.nodeProperty().addListener((obs, oldN, newN) -> {
                        if (newN != null) newN.setStyle("-fx-bar-fill: " + color + "; -fx-background-radius: 0 4 4 0;");
                    });
                }
                i++;
            }
        });
        return box;
    }

    /** Pie chart for category quantity-sold distribution. */
    private VBox buildPieChart(String title, ObservableList<NameValueRow> rows) {
        Label titleLabel = sectionTitle(title);

        PieChart pie = new PieChart();
        pie.setPrefHeight(300);
        pie.setLegendVisible(true);
        pie.setLabelsVisible(true);
        pie.setAnimated(false);

        for (NameValueRow r : rows) {
            PieChart.Data slice = new PieChart.Data(r.getName(), r.getValue());
            pie.getData().add(slice);
        }

        VBox box = new VBox(10, titleLabel, pie);

        // colorize slices once nodes exist
        int i = 0;
        for (PieChart.Data d : pie.getData()) {
            String color = PALETTE[i % PALETTE.length];
            if (d.getNode() != null) {
                d.getNode().setStyle("-fx-pie-color: " + color + ";");
            } else {
                final String c = color;
                d.nodeProperty().addListener((obs, oldN, newN) -> {
                    if (newN != null) newN.setStyle("-fx-pie-color: " + c + ";");
                });
            }
            i++;
        }
        return box;
    }

    /** Line chart for the daily revenue trend. */
    private VBox buildLineChart(String title, String yLabel, ObservableList<NameValueRow> rows) {
        Label titleLabel = sectionTitle(title);

        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel(yLabel);

        LineChart<String, Number> chart = new LineChart<>(xAxis, yAxis);
        chart.setPrefHeight(280);
        chart.setAnimated(false);
        chart.setLegendVisible(false);
        chart.setCreateSymbols(true);
        chart.getStylesheets().add(CHART_STYLESHEET);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Revenue");
        for (NameValueRow r : rows) {
            series.getData().add(new XYChart.Data<>(r.getName(), r.getValue()));
        }
        chart.getData().add(series);

        return new VBox(10, titleLabel, chart);
    }

    private Label sectionTitle(String text) {
        Label l = new Label(text);
        l.setFont(Font.font("System", FontWeight.BOLD, 14));
        l.setStyle("-fx-text-fill: " + TEXT_PRIMARY + ";");
        return l;
    }
}
