package tool;

import java.awt.*;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

public class BrushTool extends BaseStrokeTool {
    public BrushTool(Supplier<Float> widthSupplier,
                     Supplier<Color> colorSupplier,
                     IntSupplier capSupplier) {
        super(widthSupplier, colorSupplier, capSupplier::getAsInt, () -> BasicStroke.JOIN_ROUND);
    }

    public BrushTool() { super(8f, Color.BLACK); }
}
