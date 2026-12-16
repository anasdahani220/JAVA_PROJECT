package ma.emsi.stockflow.controller;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.shape.*;
import ma.emsi.stockflow.service.DashboardService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class MovementChart extends Region {
    private static final int DAYS = 7;
    private static final double LEFT = 45, RIGHT = 30;
    private final int[][] quantities = new int[2][DAYS];
    private final String[] dates = new String[DAYS];
    private final Label detail = new Label();
    private final Line guide = new Line();
    private double step;
    private double ceiling;
    private double plottedWidth = -1;
    private double plottedHeight;

    public MovementChart() {
        setMinSize(0, 130);
        setPrefHeight(180);
        detail.getStyleClass().add("detail");
        guide.getStyleClass().add("grid-line");
        setOnMouseMoved(event -> {
            if (step <= 0 || dates[0] == null) return;
            int day = Math.clamp(Math.round((event.getX() - LEFT) / step), 0, DAYS - 1);
            double x = LEFT + day * step;
            guide.setStartX(x);
            guide.setEndX(x);
            guide.setVisible(true);
            detail.setText(dates[day] + "\nEntrées : " + quantities[0][day] + "\nSorties : " + quantities[1][day]);
            detail.setVisible(true);
            detail.applyCss();
            detail.autosize();
            detail.relocate(x > getWidth() / 2 ? x - detail.getWidth() - 10 : x + 10, 15);
        });
        setOnMouseExited(event -> hideDetail());
    }

    private void hideDetail() {
        detail.setVisible(false);
        guide.setVisible(false);
    }

    void refresh(DashboardService service) {
        LocalDate today = LocalDate.now();
        DateTimeFormatter format = DateTimeFormatter.ofPattern("d MMM", Locale.FRANCE);
        int max = 0;
        for (int i = 0; i < DAYS; i++) {
            LocalDate date = today.minusDays(DAYS - 1 - i);
            dates[i] = date.format(format);
            quantities[0][i] = service.movementsOn(date, true);
            quantities[1][i] = service.movementsOn(date, false);
            max = Math.max(max, Math.max(quantities[0][i], quantities[1][i]));
        }
        ceiling = Math.max(4, 4 * Math.ceil(max / 4.0));
        plottedWidth = -1;
        requestLayout();
    }

    @Override protected void layoutChildren() {
        if (ceiling == 0 || getWidth() <= LEFT + RIGHT) return;
        if (getWidth() == plottedWidth && getHeight() == plottedHeight) return;
        plottedWidth = getWidth();
        plottedHeight = getHeight();
        getChildren().clear();
        double bottom = getHeight() - 30;
        double scale = (bottom - 12) / ceiling;
        step = (getWidth() - LEFT - RIGHT) / (DAYS - 1);
        for (int i = 0; i <= 4; i++) {
            double y = bottom - scale * ceiling * i / 4;
            Line grid = new Line(LEFT, y, getWidth() - RIGHT, y);
            grid.getStyleClass().add("grid-line");
            getChildren().add(grid);
            tick(Long.toString(Math.round(ceiling * i / 4)), 0, y - 10, LEFT - 6, Pos.CENTER_RIGHT);
        }
        for (int i = 0; i < DAYS; i++) {
            tick(dates[i], LEFT + step * i - 30, bottom + 7, 60, Pos.CENTER);
        }
        for (int series = 0; series < quantities.length; series++) {
            int[] values = quantities[series];
            Path line = new Path(new MoveTo(LEFT, bottom - values[0] * scale));
            // Horizontal tangents keep each segment inside its two measured values.
            for (int i = 1; i < DAYS; i++) {
                double x = LEFT + i * step;
                double y = bottom - values[i] * scale;
                line.getElements().add(new CubicCurveTo(x - step * .55, bottom - values[i-1] * scale,
                        x - step * .45, y, x, y));
            }
            Path area = new Path();
            area.getElements().addAll(line.getElements());
            area.getElements().addAll(new LineTo(getWidth() - RIGHT, bottom), new LineTo(LEFT, bottom), new ClosePath());
            area.getStyleClass().add("area" + series);
            line.getStyleClass().add("curve" + series);
            getChildren().addAll(area, line);
            for (int i = 0; i < DAYS; i++) {
                Circle point = new Circle(LEFT + step * i, bottom - values[i] * scale, 2.7);
                point.getStyleClass().add("point" + series);
                getChildren().add(point);
            }
        }
        guide.setStartY(12);
        guide.setEndY(bottom);
        hideDetail();
        getChildren().addAll(guide, detail);
        getChildren().forEach(node -> {
            node.setManaged(false);
            node.setMouseTransparent(true);
        });
    }

    private void tick(String text, double x, double y, double width, Pos alignment) {
        Label label = new Label(text);
        label.getStyleClass().add("muted");
        label.setAlignment(alignment);
        label.resizeRelocate(x, y, width, 20);
        getChildren().add(label);
    }
}
