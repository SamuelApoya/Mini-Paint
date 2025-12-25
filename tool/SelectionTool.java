package tool;

import core.CanvasSurface;
import core.PixelSurface;

import java.awt.*;

public class SelectionTool extends Tool {
    private static final float SELECTION_OUTLINE_STROKE_WIDTH = 1.5f;
    private static final float[] DASHED_LINE_PATTERN = {6f, 6f};

    private Point marqueeAnchorPoint;           // start of marquee
    private Point marqueeCurrentPoint;   

    private Rectangle committedSelectionRectangle; 
    private boolean isMovingSelection;         
    private Point selectionMoveStartPoint;        
    private final Point selectionMoveOffset = new Point();

    @Override
    public void onPress(CanvasSurface drawingSurface, Point clickPoint) {
        if (committedSelectionRectangle != null && committedSelectionRectangle.contains(clickPoint)) {
            // start moving existing selection
            isMovingSelection = true;
            selectionMoveStartPoint = clickPoint;
            selectionMoveOffset.setLocation(0, 0);
            drawingSurface.repaintSurface();
        } else {
            // start drawing a new marquee
            isMovingSelection = false;
            marqueeAnchorPoint = clickPoint;
            marqueeCurrentPoint = clickPoint;
            drawingSurface.repaintSurface();
        }
    }

    @Override
    public void onDrag(CanvasSurface drawingSurface, Point dragFromPoint, Point dragToPoint) {
        if (isMovingSelection) {
            selectionMoveOffset.x = dragToPoint.x - selectionMoveStartPoint.x;
            selectionMoveOffset.y = dragToPoint.y - selectionMoveStartPoint.y;
        } else {
            marqueeCurrentPoint = dragToPoint;
        }
        drawingSurface.repaintSurface();
    }

    @Override
    public void onRelease(CanvasSurface drawingSurface, Point releasePoint) {
        if (isMovingSelection) {
            if ((selectionMoveOffset.x != 0 || selectionMoveOffset.y != 0) && 
                committedSelectionRectangle != null && drawingSurface instanceof PixelSurface) {
                moveImageRegion((PixelSurface) drawingSurface, committedSelectionRectangle, selectionMoveOffset.x, selectionMoveOffset.y);
                committedSelectionRectangle = new Rectangle(
                        committedSelectionRectangle.x + selectionMoveOffset.x,
                        committedSelectionRectangle.y + selectionMoveOffset.y,
                        committedSelectionRectangle.width,
                        committedSelectionRectangle.height
                );
            }
            isMovingSelection = false;
            selectionMoveStartPoint = null;
            selectionMoveOffset.setLocation(0, 0);
        } else {
            marqueeCurrentPoint = releasePoint;
            Rectangle newSelectionBounds = calculateRectangleBounds(marqueeAnchorPoint, marqueeCurrentPoint);
            committedSelectionRectangle = (newSelectionBounds.width > 0 && newSelectionBounds.height > 0) ? newSelectionBounds : null;
            marqueeAnchorPoint = null;
            marqueeCurrentPoint = null;
        }
        drawingSurface.repaintSurface();
    }

    @Override
    public void paintOverlay(Graphics2D overlayGraphicsContext) {
        Rectangle rectangleToDraw = null;
        if (isMovingSelection && committedSelectionRectangle != null) {
            rectangleToDraw = new Rectangle(
                committedSelectionRectangle.x + selectionMoveOffset.x, 
                committedSelectionRectangle.y + selectionMoveOffset.y, 
                committedSelectionRectangle.width, 
                committedSelectionRectangle.height
            );
        } else if (marqueeAnchorPoint != null && marqueeCurrentPoint != null) {
            rectangleToDraw = calculateRectangleBounds(marqueeAnchorPoint, marqueeCurrentPoint);
        } else if (committedSelectionRectangle != null) {
            rectangleToDraw = committedSelectionRectangle;
        }
        
        if (rectangleToDraw != null) {
            enableAntialias(overlayGraphicsContext);
            overlayGraphicsContext.setColor(Color.BLACK);
            overlayGraphicsContext.setStroke(new BasicStroke(
                    SELECTION_OUTLINE_STROKE_WIDTH,
                    BasicStroke.CAP_BUTT,
                    BasicStroke.JOIN_MITER,
                    10f,
                    DASHED_LINE_PATTERN,
                    0f
            ));
            overlayGraphicsContext.drawRect(
                rectangleToDraw.x, 
                rectangleToDraw.y, 
                rectangleToDraw.width, 
                rectangleToDraw.height
            );
        }
    }

    private static Rectangle calculateRectangleBounds(Point firstPoint, Point secondPoint) {
        int boundingBoxLeft = Math.min(firstPoint.x, secondPoint.x);
        int boundingBoxTop = Math.min(firstPoint.y, secondPoint.y);
        int boundingBoxWidth = Math.abs(firstPoint.x - secondPoint.x);
        int boundingBoxHeight = Math.abs(firstPoint.y - secondPoint.y);
        return new Rectangle(boundingBoxLeft, boundingBoxTop, boundingBoxWidth, boundingBoxHeight);
    }

    private static void moveImageRegion(PixelSurface targetSurface, Rectangle regionToMove, int horizontalOffset, int verticalOffset) {
        // Copy out the region
        Image sourceImage = targetSurface.getImage();
        if (!(sourceImage instanceof java.awt.image.BufferedImage)) return;
        java.awt.image.BufferedImage sourceBufferedImage = (java.awt.image.BufferedImage) sourceImage;

        java.awt.image.BufferedImage temporaryRegionImage =
                new java.awt.image.BufferedImage(regionToMove.width, regionToMove.height, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D temporaryGraphicsContext = temporaryRegionImage.createGraphics();
        temporaryGraphicsContext.drawImage(sourceBufferedImage, -regionToMove.x, -regionToMove.y, null);
        temporaryGraphicsContext.dispose();

        // Clear original and draw at new position
        targetSurface.withGraphics(drawingGraphicsContext -> {
            drawingGraphicsContext.setComposite(AlphaComposite.SrcOver);
            drawingGraphicsContext.setColor(Color.WHITE); // match original app's erase-to-white behavior
            drawingGraphicsContext.fillRect(regionToMove.x, regionToMove.y, regionToMove.width, regionToMove.height);
            drawingGraphicsContext.drawImage(temporaryRegionImage, regionToMove.x + horizontalOffset, regionToMove.y + verticalOffset, null);
        });
    }
}