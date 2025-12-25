package tool;

import core.CanvasSurface;
import java.awt.*;

public abstract class Tool {
    public abstract void onPress(CanvasSurface surface, Point point);
    public abstract void onDrag(CanvasSurface surface, Point startPoint, Point endPoint);
    public abstract void onRelease(CanvasSurface surface, Point point);
    public abstract void paintOverlay(Graphics2D graphics2D);

    protected static void enableAntialias(Graphics2D graphics2) {
        graphics2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    }

    public void onSelected(CanvasSurface surface, Component parent) {}
}
