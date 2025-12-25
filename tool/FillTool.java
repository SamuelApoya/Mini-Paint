package tool;

import core.CanvasSurface;
import core.PixelSurface;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.Supplier;

public class FillTool extends Tool {
    private final Supplier<Color> fillColorProvider;
    private final int colorTolerance; // 0..765

    public FillTool(Supplier<Color> fillColorProvider) { 
        this(fillColorProvider, 40); 
    }

    public FillTool(Supplier<Color> fillColorProvider, int colorTolerance) {
        this.fillColorProvider = fillColorProvider;
        this.colorTolerance = Math.max(0, colorTolerance);
    }

    @Override
    public void onPress(CanvasSurface drawingSurface, Point clickPoint) {
        if (!(drawingSurface instanceof PixelSurface)) return;
        BufferedImage canvasImage = ((PixelSurface) drawingSurface).getImage();
        if (clickPoint.x < 0 || clickPoint.y < 0 || 
            clickPoint.x >= canvasImage.getWidth() || clickPoint.y >= canvasImage.getHeight()) {
            return;
        }

        int targetColorRgb = canvasImage.getRGB(clickPoint.x, clickPoint.y);
        int replacementColorRgb = fillColorProvider.get().getRGB();
        if (targetColorRgb == replacementColorRgb) return;

        performFloodFill(canvasImage, clickPoint.x, clickPoint.y, targetColorRgb, replacementColorRgb);
        drawingSurface.repaintSurface();
    }

    @Override 
    public void onDrag(CanvasSurface drawingSurface, Point dragFromPoint, Point dragToPoint) {}
    
    @Override 
    public void onRelease(CanvasSurface drawingSurface, Point releasePoint) {}
    
    @Override 
    public void paintOverlay(Graphics2D overlayGraphicsContext) {}

    private void performFloodFill(BufferedImage targetImage, int startX, int startY, int targetColorRgb, int replacementColorRgb) {
        int imageWidth = targetImage.getWidth();
        int imageHeight = targetImage.getHeight();
        Deque<Point> pixelQueue = new ArrayDeque<>();
        pixelQueue.add(new Point(startX, startY));
        
        while (!pixelQueue.isEmpty()) {
            Point currentPixel = pixelQueue.removeFirst();
            int pixelX = currentPixel.x;
            int pixelY = currentPixel.y;
            
            if (pixelX < 0 || pixelY < 0 || pixelX >= imageWidth || pixelY >= imageHeight) {
                continue;
            }
            
            int currentPixelColor = targetImage.getRGB(pixelX, pixelY);
            if (!areColorsSimilar(currentPixelColor, targetColorRgb, colorTolerance) || 
                currentPixelColor == replacementColorRgb) {
                continue;
            }
            
            targetImage.setRGB(pixelX, pixelY, replacementColorRgb);
            pixelQueue.add(new Point(pixelX + 1, pixelY));
            pixelQueue.add(new Point(pixelX - 1, pixelY));
            pixelQueue.add(new Point(pixelX, pixelY + 1));
            pixelQueue.add(new Point(pixelX, pixelY - 1));
        }
    }

    private static boolean areColorsSimilar(int firstColorRgb, int secondColorRgb, int toleranceThreshold) {
        int firstColorRed = (firstColorRgb >> 16) & 0xFF;
        int firstColorGreen = (firstColorRgb >> 8) & 0xFF;
        int firstColorBlue = firstColorRgb & 0xFF;
        
        int secondColorRed = (secondColorRgb >> 16) & 0xFF;
        int secondColorGreen = (secondColorRgb >> 8) & 0xFF;
        int secondColorBlue = secondColorRgb & 0xFF;
        
        int colorDistance = Math.abs(firstColorRed - secondColorRed) + 
                           Math.abs(firstColorGreen - secondColorGreen) + 
                           Math.abs(firstColorBlue - secondColorBlue);
        return colorDistance <= toleranceThreshold;
    }
}