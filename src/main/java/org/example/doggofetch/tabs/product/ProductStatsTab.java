package org.example.doggofetch.tabs.product;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Tab;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.text.Text;
import org.example.doggofetch.pojo.Category;
import org.example.doggofetch.pojo.Product;
import org.example.doggofetch.tables.CategoryTable;
import org.example.doggofetch.tables.ProductTable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * ProductStatsTab
 * @author katkoe 04.14.26 (pie chart of products per category)
 * Dec 2026 - bar graph with three views; low-stock products highlighted in red.
 */
public class ProductStatsTab extends Tab {
    /** Products with fewer units than this are flagged as low stock. */
    public static final int LOW_STOCK = 10;

    private static final String STOCK_BY_PRODUCT = "Units in stock, by product";
    private static final String STOCK_BY_CATEGORY = "Units in stock, by category";
    private static final String PRODUCTS_PER_CATEGORY = "Number of products, by category";

    private static ProductStatsTab instance;

    private final CategoryAxis xAxis = new CategoryAxis();
    private final NumberAxis yAxis = new NumberAxis();
    private final BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
    private final ComboBox<String> view = new ComboBox<>(
            FXCollections.observableArrayList(STOCK_BY_PRODUCT, STOCK_BY_CATEGORY, PRODUCTS_PER_CATEGORY));
    private final Text lowStockNote = new Text("");

    private ProductStatsTab() {
        this.setText("Stock Overview");

        barChart.setLegendVisible(false);
        barChart.setAnimated(false);
        yAxis.setMinorTickVisible(false);
        view.getSelectionModel().select(STOCK_BY_PRODUCT);
        view.setOnAction(e -> generateChart());

        Button refresh = new Button("Refresh");
        refresh.setOnAction(e -> generateChart());

        HBox top = new HBox(10, new Text("Show"), view, refresh);
        top.setPadding(new Insets(10));
        HBox bottom = new HBox(lowStockNote);
        bottom.setPadding(new Insets(10));

        BorderPane root = new BorderPane();
        root.setTop(top);
        root.setCenter(barChart);
        root.setBottom(bottom);
        this.setContent(root);

        this.setOnSelectionChanged(e -> {
            if (isSelected()) generateChart();
        });
        generateChart();
    }

    /** Rebuilds the chart from the database for the selected view. */
    public void generateChart() {
        List<Product> products = ProductTable.getInstance().getAllProducts();
        Map<Integer, String> categoryNames = new LinkedHashMap<>();
        for (Category c : CategoryTable.getInstance().getAllCategory()) categoryNames.put(c.getId(), c.getName());

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        List<String> lowStock = new ArrayList<>();
        String selected = view.getValue() == null ? STOCK_BY_PRODUCT : view.getValue();

        if (STOCK_BY_PRODUCT.equals(selected)) {
            barChart.setTitle("Units in stock per product");
            xAxis.setLabel("Product");
            yAxis.setLabel("Units");
            for (Product p : products) {
                XYChart.Data<String, Number> bar = new XYChart.Data<>(p.getName(), p.getQuantity());
                if (p.getQuantity() < LOW_STOCK) {
                    lowStock.add(p.getName() + " (" + p.getQuantity() + ")");
                    // the bar's node only exists once the chart lays it out
                    bar.nodeProperty().addListener((obs, old, node) -> {
                        if (node != null) node.setStyle("-fx-bar-fill: #d62728;");
                    });
                }
                series.getData().add(bar);
            }
        } else {
            boolean countUnits = STOCK_BY_CATEGORY.equals(selected);
            barChart.setTitle(countUnits ? "Units in stock per category" : "Products per category");
            xAxis.setLabel("Category");
            yAxis.setLabel(countUnits ? "Units" : "Products");
            Map<String, Integer> totals = new LinkedHashMap<>();
            for (Product p : products) {
                String name = categoryNames.getOrDefault(p.getCategory(), "Uncategorised");
                totals.merge(name, countUnits ? p.getQuantity() : 1, Integer::sum);
            }
            for (Map.Entry<String, Integer> t : totals.entrySet()) {
                series.getData().add(new XYChart.Data<>(t.getKey(), t.getValue()));
            }
            for (Product p : products) {
                if (p.getQuantity() < LOW_STOCK) lowStock.add(p.getName() + " (" + p.getQuantity() + ")");
            }
        }

        barChart.getData().setAll(List.of(series));
        lowStockNote.setText(products.isEmpty() ? "No products yet. Add products to see your stock levels here."
                : lowStock.isEmpty() ? "Everything is stocked. No product is below " + LOW_STOCK + " units."
                : "Running low (red bars, under " + LOW_STOCK + " units): " + String.join(", ", lowStock));
    }

    public static ProductStatsTab getInstance() {
        if (instance == null) {
            instance = new ProductStatsTab();
        }
        return instance;
    }
}
