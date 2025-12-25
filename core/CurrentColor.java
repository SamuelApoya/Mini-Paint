package core;

import java.awt.Color;
import java.util.Objects;
import java.util.function.Supplier;

public class CurrentColor implements Supplier<Color> {
    private Color currentColor;

    public CurrentColor(Color initialColor) {
        this.currentColor = Objects.requireNonNull(initialColor, "initialColor must not be null");
    }

    @Override
    public Color get() {
        return currentColor;
    }

    public void set(Color newColor) {
        this.currentColor = Objects.requireNonNull(newColor, "newColor must not be null");
    }
}
