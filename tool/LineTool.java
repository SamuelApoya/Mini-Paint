package tool;

import core.CanvasSurface;
import java.awt.*;
import java.awt.geom.Line2D;
import java.util.function.Supplier;

public class LineTool extends Tool {
    private static final float DEFAULT_STROKE_WIDTH = 3f;
    private static final Color DEFAULT_STROKE_COLOR = Color.BLACK;

    private final Supplier<Color> strokeColorProvider;
    private final Supplier<Float> strokeWidthProvider;

    private Point lineStartPoint;
    private Point lineCurrentEndPoint;

    public LineTool() {
        this(() -> DEFAULT_STROKE_COLOR, () -> DEFAULT_STROKE_WIDTH);
    }

    public LineTool(Supplier<Color> strokeColorProvider) {
        this(strokeColorProvider, () -> DEFAULT_STROKE_WIDTH);
    }

    public LineTool(Supplier<Color> strokeColorProvider, Supplier<Float> strokeWidthProvider) {
        this.strokeColorProvider = strokeColorProvider;
        this.strokeWidthProvider = strokeWidthProvider;
    }

    @Override
    public void onPress(CanvasSurface drawingSurface, Point initialPressPoint) {
        lineStartPoint = initialPressPoint;
        lineCurrentEndPoint = initialPressPoint;
    }

    @Override
    public void onDrag(CanvasSurface drawingSurface, Point dragFromPoint, Point dragToPoint) {
        lineCurrentEndPoint = dragToPoint;
        drawingSurface.repaintSurface();
    }

    @Override
    public void onRelease(CanvasSurface drawingSurface, Point finalReleasePoint) {
        lineCurrentEndPoint = finalReleasePoint;
        if (lineStartPoint != null && lineCurrentEndPoint != null) {
            Point lineBeginPoint = lineStartPoint;
            Point lineEndPoint = lineCurrentEndPoint;
            drawingSurface.withGraphics(drawingGraphicsContext -> {
                enableAntialias(drawingGraphicsContext);
                drawingGraphicsContext.setColor(strokeColorProvider.get());
                drawingGraphicsContext.setStroke(new BasicStroke(
                    strokeWidthProvider.get(), 
                    BasicStroke.CAP_ROUND, 
                    BasicStroke.JOIN_ROUND
                ));
                drawingGraphicsContext.draw(new Line2D.Float(lineBeginPoint, lineEndPoint));
            });
        }
        lineStartPoint = null;
        lineCurrentEndPoint = null;
        drawingSurface.repaintSurface();
    }

    @Override
    public void paintOverlay(Graphics2D overlayGraphicsContext) {
        if (lineStartPoint != null && lineCurrentEndPoint != null) {
            enableAntialias(overlayGraphicsContext);
            Color baseStrokeColor = strokeColorProvider.get();
            Color transparentOverlayColor = new Color(
                baseStrokeColor.getRed(), 
                baseStrokeColor.getGreen(), 
                baseStrokeColor.getBlue(), 
                160
            );
            overlayGraphicsContext.setColor(transparentOverlayColor);
            overlayGraphicsContext.setStroke(new BasicStroke(
                strokeWidthProvider.get(), 
                BasicStroke.CAP_ROUND, 
                BasicStroke.JOIN_ROUND
            ));
            overlayGraphicsContext.draw(new Line2D.Float(lineStartPoint, lineCurrentEndPoint));
        }
    }
}