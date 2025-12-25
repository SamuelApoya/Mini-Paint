package tool;

import java.awt.*;
import java.util.function.Supplier;

public class PencilTool extends BaseStrokeTool {
    public PencilTool(Supplier<Float> widthSupplier, Supplier<Color> colorSupplier) {
        super(widthSupplier, colorSupplier, () -> BasicStroke.CAP_BUTT, () -> BasicStroke.JOIN_MITER);
    }

    public PencilTool() { super(1f, Color.BLACK); }
}
