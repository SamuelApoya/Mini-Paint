package tool;

import core.CanvasSurface;
import java.awt.*;
import java.util.function.Supplier;

public class RectangleTool extends Tool {
    private static final float DEFAULT_STROKE_WIDTH = 2f;
    private static final Color DEFAULT_STROKE_COLOR = Color.BLACK;

    private final Supplier<Color> strokeColorProvider;
    private final Supplier<Float> strokeWidthProvider;

    private Point rectangleStartPoint;
    private Point rectangleCurrentPoint;

    public RectangleTool() {
        this(() -> DEFAULT_STROKE_COLOR, () -> DEFAULT_STROKE_WIDTH);
    }

    public RectangleTool(Supplier<Color> strokeColorProvider) {
        this(strokeColorProvider, () -> DEFAULT_STROKE_WIDTH);
    }

    public RectangleTool(Supplier<Color> strokeColorProvider, Supplier<Float> strokeWidthProvider) {
        this.strokeColorProvider = strokeColorProvider;
        this.strokeWidthProvider = strokeWidthProvider;
    }

    @Override
    public void onPress(CanvasSurface drawingSurface, Point initialPressPoint) {
        rectangleStartPoint = initialPressPoint;
        rectangleCurrentPoint = initialPressPoint;
    }

    @Override
    public void onDrag(CanvasSurface drawingSurface, Point dragFromPoint, Point dragToPoint) {
        rectangleCurrentPoint = dragToPoint;
        drawingSurface.repaintSurface();
    }

    @Override
    public void onRelease(CanvasSurface drawingSurface, Point finalReleasePoint) {
        rectangleCurrentPoint = finalReleasePoint;
        if (rectangleStartPoint != null && rectangleCurrentPoint != null) {
            Rectangle rectangleBounds = calculateBounds(rectangleStartPoint, rectangleCurrentPoint);
            drawingSurface.withGraphics(drawingGraphicsContext -> {
                enableAntialias(drawingGraphicsContext);
                drawingGraphicsContext.setColor(strokeColorProvider.get());
                drawingGraphicsContext.setStroke(new BasicStroke(strokeWidthProvider.get()));
                drawingGraphicsContext.drawRect(
                    rectangleBounds.x, 
                    rectangleBounds.y, 
                    rectangleBounds.width, 
                    rectangleBounds.height
                );
            });
        }
        rectangleStartPoint = null;
        rectangleCurrentPoint = null;
        drawingSurface.repaintSurface();
    }

    @Override
    public void paintOverlay(Graphics2D overlayGraphicsContext) {
        if (rectangleStartPoint != null && rectangleCurrentPoint != null) {
            enableAntialias(overlayGraphicsContext);
            Rectangle previewRectangleBounds = calculateBounds(rectangleStartPoint, rectangleCurrentPoint);
            Color baseStrokeColor = strokeColorProvider.get();
            Color transparentOverlayColor = new Color(
                baseStrokeColor.getRed(), 
                baseStrokeColor.getGreen(), 
                baseStrokeColor.getBlue(), 
                160
            );
            overlayGraphicsContext.setColor(transparentOverlayColor);
            overlayGraphicsContext.setStroke(new BasicStroke(strokeWidthProvider.get()));
            overlayGraphicsContext.drawRect(
                previewRectangleBounds.x, 
                previewRectangleBounds.y, 
                previewRectangleBounds.width, 
                previewRectangleBounds.height
            );
        }
    }

    private static Rectangle calculateBounds(Point firstPoint, Point secondPoint) {
        int boundingBoxTopLeftX = Math.min(firstPoint.x, secondPoint.x);
        int boundingBoxTopLeftY = Math.min(firstPoint.y, secondPoint.y);
        int boundingBoxWidth = Math.abs(firstPoint.x - secondPoint.x);
        int boundingBoxHeight = Math.abs(firstPoint.y - secondPoint.y);
        return new Rectangle(boundingBoxTopLeftX, boundingBoxTopLeftY, boundingBoxWidth, boundingBoxHeight);
    }
}