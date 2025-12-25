package core;

import java.awt.image.BufferedImage;

/** Immutable snapshot of the canvas pixels (Memento). */
public final class CanvasMemento {
    private final BufferedImage image;

    public CanvasMemento(BufferedImage image) {
        this.image = image;
    }

    public BufferedImage getImage() {
        return image;
    }
}
