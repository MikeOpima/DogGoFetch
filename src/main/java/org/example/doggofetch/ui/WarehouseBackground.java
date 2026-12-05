package org.example.doggofetch.ui;

import javafx.animation.AnimationTimer;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.transform.Scale;

/**
 * WarehouseBackground
 * Animated top-down ("drone shot") view of a warehouse floor: pallet racking, aisle lines,
 * forklifts driving the aisles with headlights, and a slow camera drift.
 * Everything is drawn in code - no video file or extra media module needed.
 * The static floor is rendered once into an image tile; each frame only the camera
 * position and the forklifts change. The animation pauses when the pane is not on screen.
 * Dec 2026
 */
public class WarehouseBackground extends Pane {
    // layout of one block: two back-to-back racks + an aisle, and a rack run + a cross aisle
    private static final double RACK = 34, GAP = 4, AISLE = 72, BLOCK_W = RACK * 2 + GAP + AISLE;
    private static final double RUN = 360, CROSS = 110, BLOCK_H = RUN + CROSS, CELL = 30;
    private static final int COLS = 6, ROWS = 3;
    private static final double TILE_W = BLOCK_W * COLS, TILE_H = BLOCK_H * ROWS;

    private static final double ANGLE = -12, ZOOM = 1.35, PAN_X = 14, PAN_Y = 9;

    private static final Color FLOOR = Color.rgb(24, 28, 35);
    private static final Color RACK_BED = Color.rgb(18, 21, 27);
    private static final Color BEAM = Color.rgb(234, 118, 28);
    private static final Color UPRIGHT = Color.rgb(37, 99, 235);
    private static final Color SAFETY = Color.rgb(250, 204, 21);
    private static final Color[] PALLETS = {
            Color.rgb(150, 111, 72), Color.rgb(166, 124, 82), Color.rgb(132, 98, 64), Color.rgb(176, 138, 92),
            Color.rgb(70, 110, 150), Color.rgb(78, 128, 96), Color.rgb(40, 44, 52), Color.rgb(158, 118, 76)
    };

    private final Canvas canvas = new Canvas();
    private final Image tile;
    private final AnimationTimer timer;
    private long startNanos = -1;

    public WarehouseBackground() {
        getStyleClass().add("warehouse-background");
        getChildren().add(canvas);
        canvas.widthProperty().bind(widthProperty());
        canvas.heightProperty().bind(heightProperty());
        setMinSize(0, 0);

        tile = renderTile();

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (startNanos < 0) startNanos = now;
                draw((now - startNanos) / 1_000_000_000.0);
            }
        };
        // run only while on screen
        sceneProperty().addListener((obs, oldScene, scene) -> {
            if (scene != null) timer.start(); else timer.stop();
        });
    }

    // ---------- static floor tile ----------

    private Image renderTile() {
        Canvas c = new Canvas(TILE_W, TILE_H);
        GraphicsContext g = c.getGraphicsContext2D();
        g.setFill(FLOOR);
        g.fillRect(0, 0, TILE_W, TILE_H);

        // concrete slab joints
        g.setStroke(Color.rgb(255, 255, 255, 0.03));
        g.setLineWidth(1);
        for (double x = 0; x < TILE_W; x += 48) g.strokeLine(x, 0, x, TILE_H);
        for (double y = 0; y < TILE_H; y += 48) g.strokeLine(0, y, TILE_W, y);

        for (int r = 0; r < ROWS; r++) {
            double y0 = r * BLOCK_H;
            double crossY = y0 + RUN;

            // overhead light pools in the cross aisle
            for (int c2 = 0; c2 < COLS; c2++) {
                double lx = c2 * BLOCK_W + RACK * 2 + GAP + AISLE / 2, ly = crossY + CROSS / 2;
                g.setFill(new RadialGradient(0, 0, lx, ly, 120, false, CycleMethod.NO_CYCLE,
                        new Stop(0, Color.rgb(255, 236, 200, 0.10)), new Stop(1, Color.TRANSPARENT)));
                g.fillOval(lx - 120, ly - 120, 240, 240);
            }

            // dashed safety lines along the cross aisle
            g.setStroke(SAFETY.deriveColor(0, 1, 1, 0.65));
            g.setLineWidth(3);
            g.setLineDashes(14, 12);
            g.strokeLine(0, crossY + 8, TILE_W, crossY + 8);
            g.strokeLine(0, crossY + CROSS - 8, TILE_W, crossY + CROSS - 8);
            g.setLineDashes();

            for (int col = 0; col < COLS; col++) {
                double x0 = col * BLOCK_W;
                double aisleX = x0 + RACK * 2 + GAP;

                // solid aisle edge lines
                g.setStroke(SAFETY.deriveColor(0, 1, 1, 0.45));
                g.setLineWidth(2);
                g.strokeLine(aisleX + 6, y0, aisleX + 6, y0 + RUN);
                g.strokeLine(aisleX + AISLE - 6, y0, aisleX + AISLE - 6, y0 + RUN);

                for (int side = 0; side < 2; side++) {
                    double rx = x0 + side * (RACK + GAP);
                    g.setFill(RACK_BED);
                    g.fillRect(rx, y0, RACK, RUN);

                    int cells = (int) (RUN / CELL);
                    for (int i = 0; i < cells; i++) {
                        int v = hash(col * 2 + side, r * 100 + i, 0);
                        if (Math.floorMod(v, 11) == 0) continue; // empty slot
                        double pad = 3 + Math.floorMod(v >> 5, 3);
                        double cy = y0 + i * CELL;
                        g.setFill(PALLETS[Math.floorMod(v, PALLETS.length)]);
                        g.fillRect(rx + pad, cy + 3, RACK - pad * 2, CELL - 6);
                        g.setStroke(Color.rgb(0, 0, 0, 0.2));
                        g.setLineWidth(1);
                        g.strokeLine(rx + pad, cy + CELL / 2, rx + RACK - pad, cy + CELL / 2);
                    }
                    // orange beams along both long edges, blue uprights across
                    g.setStroke(BEAM);
                    g.setLineWidth(3);
                    g.strokeLine(rx, y0, rx, y0 + RUN);
                    g.strokeLine(rx + RACK, y0, rx + RACK, y0 + RUN);
                    g.setFill(UPRIGHT);
                    for (double i = 0; i <= RUN; i += CELL * 3) g.fillRect(rx - 1, y0 + i - 2, RACK + 2, 3);
                }
            }
        }

        // 2x so it stays crisp on high-DPI screens
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(FLOOR);
        params.setTransform(new Scale(2, 2));
        return c.snapshot(params, null);
    }

    // ---------- per-frame drawing ----------

    private void draw(double t) {
        double w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        GraphicsContext g = canvas.getGraphicsContext2D();

        g.setFill(FLOOR);
        g.fillRect(0, 0, w, h);

        double zoom = ZOOM * (1 + 0.04 * Math.sin(t / 9)); // gentle "breathing" like a drone
        double camX = (t * PAN_X) % TILE_W, camY = (t * PAN_Y) % TILE_H;
        double reach = Math.hypot(w, h) / 2 / zoom + 120;

        g.save();
        g.translate(w / 2, h / 2);
        g.rotate(ANGLE);
        g.scale(zoom, zoom);
        g.translate(-camX, -camY);

        int ix0 = (int) Math.floor((camX - reach) / TILE_W), ix1 = (int) Math.floor((camX + reach) / TILE_W);
        int iy0 = (int) Math.floor((camY - reach) / TILE_H), iy1 = (int) Math.floor((camY + reach) / TILE_H);
        for (int ix = ix0; ix <= ix1; ix++) {
            for (int iy = iy0; iy <= iy1; iy++) {
                g.drawImage(tile, ix * TILE_W, iy * TILE_H, TILE_W, TILE_H);
            }
        }
        for (int ix = ix0; ix <= ix1; ix++) {
            for (int iy = iy0; iy <= iy1; iy++) {
                drawVehicles(g, ix * TILE_W, iy * TILE_H, t);
            }
        }
        g.restore();

        // tint + vignette so foreground text stays readable
        g.setFill(Color.rgb(8, 14, 28, 0.50));
        g.fillRect(0, 0, w, h);
        g.setFill(new RadialGradient(0, 0, w / 2, h / 2, Math.max(w, h) * 0.75, false, CycleMethod.NO_CYCLE,
                new Stop(0.35, Color.TRANSPARENT), new Stop(1, Color.rgb(3, 6, 14, 0.85))));
        g.fillRect(0, 0, w, h);
    }

    private void drawVehicles(GraphicsContext g, double ox, double oy, double t) {
        // one forklift per aisle, driving up or down
        for (int c = 0; c < COLS; c++) {
            double speed = 40 + Math.floorMod(hash(c, 7, 1), 40);
            int dir = (c % 2 == 0) ? -1 : 1;
            double y = wrap(Math.floorMod(hash(c, 3, 2), (int) TILE_H) + dir * t * speed, TILE_H);
            double x = c * BLOCK_W + RACK * 2 + GAP + AISLE / 2;
            forklift(g, ox + x, oy + y, true, dir);
        }
        // one per cross aisle, driving left or right
        for (int r = 0; r < ROWS; r++) {
            double speed = 55 + Math.floorMod(hash(r, 9, 3), 35);
            int dir = (r % 2 == 0) ? 1 : -1;
            double x = wrap(Math.floorMod(hash(r, 5, 4), (int) TILE_W) + dir * t * speed, TILE_W);
            double y = r * BLOCK_H + RUN + CROSS / 2;
            forklift(g, ox + x, oy + y, false, dir);
        }
    }

    private static void forklift(GraphicsContext g, double x, double y, boolean vertical, int dir) {
        double w = vertical ? 18 : 30, l = vertical ? 30 : 18;
        // headlight beam
        g.setFill(new Color(1, 0.94, 0.7, 0.16));
        if (vertical) {
            double fy = y + dir * l / 2;
            g.fillPolygon(new double[]{x - 7, x + 7, x + 26, x - 26},
                    new double[]{fy, fy, fy + dir * 90, fy + dir * 90}, 4);
        } else {
            double fx = x + dir * w / 2;
            g.fillPolygon(new double[]{fx, fx, fx + dir * 90, fx + dir * 90},
                    new double[]{y - 7, y + 7, y + 26, y - 26}, 4);
        }
        // shadow, body, overhead guard, forks
        g.setFill(Color.rgb(0, 0, 0, 0.35));
        g.fillRoundRect(x - w / 2 + 2, y - l / 2 + 3, w, l, 6, 6);
        g.setFill(Color.rgb(252, 196, 25));
        g.fillRoundRect(x - w / 2, y - l / 2, w, l, 6, 6);
        g.setFill(Color.rgb(28, 30, 36));
        if (vertical) {
            g.fillRect(x - w / 2 + 3, y - l / 2 + 7, w - 6, l - 14);
            double fy = dir > 0 ? y + l / 2 : y - l / 2 - 8;
            g.setFill(Color.rgb(160, 165, 175));
            g.fillRect(x - 6, fy, 3, 8);
            g.fillRect(x + 3, fy, 3, 8);
        } else {
            g.fillRect(x - w / 2 + 7, y - l / 2 + 3, w - 14, l - 6);
            double fx = dir > 0 ? x + w / 2 : x - w / 2 - 8;
            g.setFill(Color.rgb(160, 165, 175));
            g.fillRect(fx, y - 6, 8, 3);
            g.fillRect(fx, y + 3, 8, 3);
        }
        // amber warning beacon
        g.setFill(Color.rgb(255, 140, 0, 0.9));
        g.fillOval(x - 2.5, y - 2.5, 5, 5);
    }

    /** a mod m, always in [0, m). */
    private static double wrap(double a, double m) {
        double r = a % m;
        return r < 0 ? r + m : r;
    }

    /** Small deterministic hash so the layout looks random but is identical every run. */
    private static int hash(int a, int b, int c) {
        int x = (a * 73856093) ^ (b * 19349663) ^ (c * 83492791);
        x ^= x >>> 13;
        x *= 0x5bd1e995;
        x ^= x >>> 15;
        return x;
    }
}
