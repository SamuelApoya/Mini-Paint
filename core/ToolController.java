package core;

import java.awt.*;
import tool.Tool;

public class ToolController {
    private final CanvasSurface drawingSurface;
    private Tool selectedTool;
    private Point previousMousePosition;

    public ToolController(CanvasSurface drawingSurface) {
        this.drawingSurface = drawingSurface;
    }

    public void setTool(Tool toolToSelect) { 
        this.selectedTool = toolToSelect; 
    }
    
    public Tool getTool() { 
        return selectedTool; 
    }

    public void onPress(Point mousePosition) {
        if (selectedTool != null) {
            selectedTool.onPress(drawingSurface, mousePosition);
        }
        previousMousePosition = mousePosition;
        drawingSurface.repaintSurface();
    }

    public void onDrag(Point currentMousePosition) {
        if (selectedTool != null && previousMousePosition != null) {
            selectedTool.onDrag(drawingSurface, previousMousePosition, currentMousePosition);
        }
        previousMousePosition = currentMousePosition;
        drawingSurface.repaintSurface();
    }

    public void onRelease(Point finalMousePosition) {
        if (selectedTool != null) {
            selectedTool.onRelease(drawingSurface, finalMousePosition);
        }
        previousMousePosition = null;
        drawingSurface.repaintSurface();
    }

    public void paintOverlay(Graphics2D graphicsContext) {
        if (selectedTool != null) {
            selectedTool.paintOverlay(graphicsContext);
        }
    }
}