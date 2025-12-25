package tool;

import java.awt.BasicStroke;

public class BrushSettings {
    public enum Tip { ROUND, SQUARE }

    private float brushSize = 8f;
    private Tip brushTip = Tip.ROUND;

    public float getSize() { 
        return brushSize; 
    }
    
    public void setSize(float newBrushSize) { 
        brushSize = Math.max(1f, newBrushSize); 
    }

    public Tip getTip() { 
        return brushTip; 
    }
    
    public void setTip(Tip newBrushTip) { 
        brushTip = newBrushTip; 
    }

    // Map tip → BasicStroke cap
    public int getCap() {
        return brushTip == Tip.ROUND ? BasicStroke.CAP_ROUND : BasicStroke.CAP_SQUARE;
    }
}