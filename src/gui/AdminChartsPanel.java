package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import org.knowm.xchart.CategoryChart;
import org.knowm.xchart.CategoryChartBuilder;
import org.knowm.xchart.CategorySeries.CategorySeriesRenderStyle;
import org.knowm.xchart.PieChart;
import org.knowm.xchart.PieChartBuilder;
import org.knowm.xchart.XChartPanel;
import org.knowm.xchart.style.PieStyler;
import org.knowm.xchart.style.Styler;

import app.DataStore;
import enums.ClientCategory;
import enums.ReservationStatus;
import model.Agent;
import model.Client;
import model.Rental;
import model.Reservation;
import model.Subscription;
import model.User;

public class AdminChartsPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color[] CHART_COLORS = {
            new Color(147, 104, 70),
            new Color(111, 130, 93),
            new Color(183, 145, 82),
            new Color(121, 151, 145),
            new Color(166, 113, 98),
            new Color(128, 112, 148)
    };

    private final DataStore dataStore;
    private final JTabbedPane chartsTabs;

    public AdminChartsPanel(DataStore dataStore) {
        this.dataStore = dataStore;
        setLayout(new BorderLayout());

        JPanel toolbar = new JPanel();
        toolbar.setBackground(GuiTheme.SURFACE_ALT);

        JButton refresh = new JButton("Osvezi chartove");
        refresh.addActionListener(e -> rebuildCharts());
        toolbar.add(refresh);

        chartsTabs = new JTabbedPane();
        add(toolbar, BorderLayout.NORTH);
        add(chartsTabs, BorderLayout.CENTER);
        rebuildCharts();
    }

    private void rebuildCharts() {
        chartsTabs.removeAll();
        chartsTabs.addTab("Prihod 12 meseci", createRevenueChart());
        chartsTabs.addTab("Agenti 30 dana", createPieChart(
                "Opterecenje agenata za prethodnih 30 dana",
                calculateAgentWorkload()));
        chartsTabs.addTab("Statusi 30 dana", createPieChart(
                "Statusi rezervacija za prethodnih 30 dana",
                calculateReservationStatuses()));
        chartsTabs.revalidate();
        chartsTabs.repaint();
    }

    private XChartPanel<CategoryChart> createRevenueChart() {
        CategoryChart chart = new CategoryChartBuilder()
                .width(760)
                .height(420)
                .title("Prihod za prethodnih 12 meseci")
                .xAxisTitle("Mesec")
                .yAxisTitle("Prihod")
                .build();
        styleCategoryChart(chart);
        chart.getStyler().setDefaultSeriesRenderStyle(CategorySeriesRenderStyle.Line);

        List<String> months = createMonthLabels();
        Map<String, List<Double>> series = calculateRevenueByMonthAndCategory(months);
        for (Map.Entry<String, List<Double>> entry : series.entrySet()) {
            chart.addSeries(entry.getKey(), months, entry.getValue());
        }

        XChartPanel<CategoryChart> panel = new XChartPanel<>(chart);
        panel.setBackground(GuiTheme.BACKGROUND);
        return panel;
    }

    private XChartPanel<PieChart> createPieChart(String title, Map<String, Double> values) {
        PieChart chart = new PieChartBuilder()
                .width(620)
                .height(420)
                .title(title)
                .build();
        stylePieChart(chart);

        boolean hasData = false;
        for (Map.Entry<String, Double> entry : values.entrySet()) {
            if (entry.getValue() > 0) {
                chart.addSeries(entry.getKey(), entry.getValue());
                hasData = true;
            }
        }
        if (!hasData) {
            chart.addSeries("Nema podataka", 1);
        }

        XChartPanel<PieChart> panel = new XChartPanel<>(chart);
        panel.setBackground(GuiTheme.BACKGROUND);
        return panel;
    }

    private void styleCategoryChart(CategoryChart chart) {
        Styler styler = chart.getStyler();
        styler.setChartBackgroundColor(GuiTheme.SURFACE);
        styler.setPlotBackgroundColor(GuiTheme.SURFACE);
        styler.setChartFontColor(GuiTheme.TEXT);
        styler.setSeriesColors(CHART_COLORS);
        styler.setLegendVisible(true);
        styler.setLegendPosition(Styler.LegendPosition.InsideNW);
        styler.setLegendBackgroundColor(GuiTheme.SURFACE);
        styler.setLegendBorderColor(GuiTheme.BORDER);
    }

    private void stylePieChart(PieChart chart) {
        PieStyler styler = chart.getStyler();
        styler.setChartBackgroundColor(GuiTheme.SURFACE);
        styler.setPlotBackgroundColor(GuiTheme.SURFACE);
        styler.setChartFontColor(GuiTheme.TEXT);
        styler.setSeriesColors(CHART_COLORS);
        styler.setLegendVisible(true);
        styler.setLegendPosition(Styler.LegendPosition.OutsideE);
        styler.setLegendBackgroundColor(GuiTheme.SURFACE);
        styler.setLegendBorderColor(GuiTheme.BORDER);
        styler.setLabelsVisible(true);
        styler.setLabelType(PieStyler.LabelType.Percentage);
        styler.setCircular(true);
    }

    private List<String> createMonthLabels() {
        List<String> months = new ArrayList<>();
        YearMonth firstMonth = YearMonth.now().minusMonths(11);
        for (int i = 0; i < 12; i++) {
            months.add(firstMonth.plusMonths(i).toString());
        }
        return months;
    }

    private Map<String, List<Double>> calculateRevenueByMonthAndCategory(List<String> months) {
        Map<String, List<Double>> result = new LinkedHashMap<>();
        result.put("Ukupno", emptyValues(months.size()));
        result.put("BEZ KATEGORIJE", emptyValues(months.size()));
        for (ClientCategory category : ClientCategory.values()) {
            result.put(category.name(), emptyValues(months.size()));
        }

        for (Reservation reservation : dataStore.getReservations()) {
            if (reservation.getStatus() == ReservationStatus.POTVRDJENA) {
                addRevenue(result, months, reservation.getCreatedAt(),
                        reservation.getClient(), reservation.getTotalPrice());
            }
        }
        for (Rental rental : dataStore.getRentals()) {
            if (rental.getReturnDate() != null) {
                addRevenue(result, months, rental.getReturnDate(),
                        rental.getReservation().getClient(), rental.getLatePenalty());
            }
        }
        for (Subscription subscription : dataStore.getSubscriptions()) {
            addRevenue(result, months, subscription.getStartDate(), subscription.getClient(), subscription.getPrice());
        }

        return result;
    }

    private List<Double> emptyValues(int size) {
        List<Double> values = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            values.add(0.0);
        }
        return values;
    }

    private void addRevenue(Map<String, List<Double>> result, List<String> months,
            LocalDate date, Client client, double amount) {
        String month = YearMonth.from(date).toString();
        int index = months.indexOf(month);
        if (index < 0 || amount <= 0) {
            return;
        }
        addAt(result.get("Ukupno"), index, amount);
        addAt(result.get(categoryName(client)), index, amount);
    }

    private void addAt(List<Double> values, int index, double amount) {
        values.set(index, values.get(index) + amount);
    }

    private Map<String, Double> calculateAgentWorkload() {
        Map<String, Double> workload = new LinkedHashMap<>();
        LocalDate from = LocalDate.now().minusDays(30);

        for (User user : dataStore.getUsers()) {
            if (user instanceof Agent) {
                workload.put(user.getFullName(), 0.0);
            }
        }
        for (Rental rental : dataStore.getRentals()) {
            if (!rental.getPickupDate().isBefore(from)) {
                String agent = rental.getAgent().getFullName();
                workload.put(agent, workload.getOrDefault(agent, 0.0) + 1);
            }
        }

        return workload;
    }

    private Map<String, Double> calculateReservationStatuses() {
        Map<String, Double> statuses = new LinkedHashMap<>();
        LocalDate from = LocalDate.now().minusDays(30);

        for (ReservationStatus status : ReservationStatus.values()) {
            statuses.put(status.name(), 0.0);
        }
        for (Reservation reservation : dataStore.getReservations()) {
            if (!reservation.getCreatedAt().isBefore(from)) {
                String status = reservation.getStatus().name();
                statuses.put(status, statuses.get(status) + 1);
            }
        }

        return statuses;
    }

    private String categoryName(Client client) {
        ClientCategory category = client.getCategory();
        return category == null ? "BEZ KATEGORIJE" : category.name();
    }
}

