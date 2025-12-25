package tool;

import core.CanvasSurface;
import java.awt.*;
import java.util.function.Supplier;

public class CircleTool extends Tool {
    private static final float DEFAULT_STROKE_WIDTH = 2f;
    private static final Color DEFAULT_STROKE_COLOR = Color.BLACK;

    private final Supplier<Color> strokeColorProvider;
    private final Supplier<Float> strokeWidthProvider;

    private Point circleStartPoint;
    private Point circleCurrentPoint;

    public CircleTool() {
        this(() -> DEFAULT_STROKE_COLOR, () -> DEFAULT_STROKE_WIDTH);
    }

    public CircleTool(Supplier<Color> strokeColorProvider) {
        this(strokeColorProvider, () -> DEFAULT_STROKE_WIDTH);
    }

    public CircleTool(Supplier<Color> strokeColorProvider, Supplier<Float> strokeWidthProvider) {
        this.strokeColorProvider = strokeColorProvider;
        this.strokeWidthProvider = strokeWidthProvider;
    }

    @Override
    public void onPress(CanvasSurface drawingSurface, Point initialPressPoint) {
        circleStartPoint = initialPressPoint;
        circleCurrentPoint = initialPressPoint;
    }

    @Override
    public void onDrag(CanvasSurface drawingSurface, Point dragFromPoint, Point dragToPoint) {
        circleCurrentPoint = dragToPoint;
        drawingSurface.repaintSurface();
    }

    @Override
    public void onRelease(CanvasSurface drawingSurface, Point finalReleasePoint) {
        circleCurrentPoint = finalReleasePoint;
        if (circleStartPoint != null && circleCurrentPoint != null) {
            Rectangle circleBoundingRectangle = calculateBounds(circleStartPoint, circleCurrentPoint);
            drawingSurface.withGraphics(drawingGraphicsContext -> {
                enableAntialias(drawingGraphicsContext);
                drawingGraphicsContext.setColor(strokeColorProvider.get());
                drawingGraphicsContext.setStroke(new BasicStroke(strokeWidthProvider.get()));
                drawingGraphicsContext.drawOval(
                    circleBoundingRectangle.x, 
                    circleBoundingRectangle.y, 
                    circleBoundingRectangle.width, 
                    circleBoundingRectangle.height
                );
            });
        }
        circleStartPoint = null;
        circleCurrentPoint = null;
        drawingSurface.repaintSurface();
    }

    @Override
    public void paintOverlay(Graphics2D overlayGraphicsContext) {
        if (circleStartPoint != null && circleCurrentPoint != null) {
            enableAntialias(overlayGraphicsContext);
            Rectangle previewCircleBounds = calculateBounds(circleStartPoint, circleCurrentPoint);
            Color baseStrokeColor = strokeColorProvider.get();
            Color transparentOverlayColor = new Color(
                baseStrokeColor.getRed(), 
                baseStrokeColor.getGreen(), 
                baseStrokeColor.getBlue(), 
                160
            );
            overlayGraphicsContext.setColor(transparentOverlayColor);
            overlayGraphicsContext.setStroke(new BasicStroke(strokeWidthProvider.get()));
            overlayGraphicsContext.drawOval(
                previewCircleBounds.x, 
                previewCircleBounds.y, 
                previewCircleBounds.width, 
                previewCircleBounds.height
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