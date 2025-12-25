package tool;

import core.CanvasSurface;

import java.awt.*;
import java.awt.geom.Line2D;
import java.util.function.Supplier;

public abstract class BaseStrokeTool extends Tool {
    private final Supplier<Float> strokeWidthProvider;
    private final Supplier<Color> strokeColorProvider;
    private final Supplier<Integer> strokeCapStyleProvider;
    private final Supplier<Integer> strokeJoinStyleProvider;

    private Point previousDrawingPoint;

    protected BaseStrokeTool(float fixedStrokeWidth, Color fixedStrokeColor) {
        this(() -> fixedStrokeWidth,
             () -> fixedStrokeColor,
             () -> BasicStroke.CAP_ROUND,
             () -> BasicStroke.JOIN_ROUND);
    }

    protected BaseStrokeTool(Supplier<Float> strokeWidthProvider,
                             Supplier<Color> strokeColorProvider,
                             Supplier<Integer> strokeCapStyleProvider,
                             Supplier<Integer> strokeJoinStyleProvider) {
        this.strokeWidthProvider = strokeWidthProvider;
        this.strokeColorProvider = strokeColorProvider;
        this.strokeCapStyleProvider = strokeCapStyleProvider;
        this.strokeJoinStyleProvider = strokeJoinStyleProvider;
    }

    @Override
    public void onPress(CanvasSurface drawingSurface, Point initialPressPoint) {
        previousDrawingPoint = initialPressPoint;
        drawStroke(drawingSurface, initialPressPoint, initialPressPoint);
    }

    @Override
    public void onDrag(CanvasSurface drawingSurface, Point dragStartPoint, Point dragEndPoint) {
        drawStroke(drawingSurface, dragStartPoint, dragEndPoint);
        previousDrawingPoint = dragEndPoint;
    }

    @Override
    public void onRelease(CanvasSurface drawingSurface, Point finalReleasePoint) {
        if (previousDrawingPoint != null) {
            drawStroke(drawingSurface, previousDrawingPoint, finalReleasePoint);
        }
        previousDrawingPoint = null;
    }

    @Override
    public void paintOverlay(Graphics2D overlayGraphicsContext) { }

    private void drawStroke(CanvasSurface targetSurface, Point lineStartPoint, Point lineEndPoint) {
        targetSurface.withGraphics(drawingGraphicsContext -> {
            enableAntialias(drawingGraphicsContext);
            drawingGraphicsContext.setColor(strokeColorProvider.get());
            drawingGraphicsContext.setStroke(new BasicStroke(
                    strokeWidthProvider.get(),
                    strokeCapStyleProvider.get(),
                    strokeJoinStyleProvider.get()
            ));
            drawingGraphicsContext.draw(new Line2D.Float(lineStartPoint, lineEndPoint));
        });
    }
}