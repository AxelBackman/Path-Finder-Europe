import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.util.Objects;

public class Location extends Circle implements Node {
    public static final int RADIUS = 7;
    public static final Color DESELECTED_COLOR = Color.BLUE;
    public static final Color SELECTED_COLOR = Color.RED;
    private final double x;
    private final double y;
    private final String name;
    private boolean color;

    public Location(double x, double y, String name) {
        super(x, y, RADIUS, DESELECTED_COLOR);
        this.x = x;
        this.y = y;
        this.name = name;
        this.color = false;
    }

    public void setChangeColor(boolean color) {
        this.color = color;
        if (color) {
            this.setFill(SELECTED_COLOR);
        } else {
            this.setFill(DESELECTED_COLOR);
        }
    }

    public boolean getChangeColor() {
        return color;
    }

    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
       Location location = (Location) o;
        return Double.compare(location.x, x) == 0 && Double.compare(location.y, y) == 0 && Objects.equals(name, location.name);
    }

    @Override
    public String toString() {
        return name + ";" + getCenterX() + ";" + getCenterY();
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y, name);
    }
}
