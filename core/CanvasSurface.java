package core;

import java.awt.*;

public interface CanvasSurface {
    void withGraphics(java.util.function.Consumer<Graphics2D> graphics2d);
    void repaintSurface();
    Dimension getSize();
}
