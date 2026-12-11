package org.example.chart;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartFrame;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.data.category.DefaultCategoryDataset;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.text.DecimalFormat;
import java.util.List;

public class ChartBuilder {

    public JFreeChart buildBarChart(String title, String xLabel, String yLabel,
                                    String series, List<Object[]> rows, double yMin) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (Object[] row : rows) {
            dataset.addValue(((Number) row[1]).doubleValue(), series, row[0].toString());
        }

        JFreeChart chart = ChartFactory.createBarChart(
                title, xLabel, yLabel, dataset, PlotOrientation.VERTICAL, false, true, false);

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);

        NumberAxis axis = (NumberAxis) plot.getRangeAxis();
        axis.setRange(yMin, axis.getUpperBound() + 1);

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setBarPainter(new StandardBarPainter());
        renderer.setSeriesPaint(0, new Color(52, 101, 164));
        renderer.setDefaultItemLabelGenerator(
                new StandardCategoryItemLabelGenerator("{2}", new DecimalFormat("0.00")));
        renderer.setDefaultItemLabelsVisible(true);
        return chart;
    }

    public void saveAsPng(JFreeChart chart, String path) throws IOException {
        File file = new File(path);
        file.getParentFile().mkdirs();
        ChartUtils.saveChartAsPNG(file, chart, 900, 550);
    }

    public void show(JFreeChart chart, String windowTitle) {
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }
        ChartFrame frame = new ChartFrame(windowTitle, chart);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}