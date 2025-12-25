package tool;

import java.awt.*;
import java.util.function.Supplier;

public class EraserTool extends BaseStrokeTool {
    public EraserTool() { super(18f, Color.WHITE); }

    public EraserTool(Supplier<Float> widthSupplier) {
        super(widthSupplier, () -> Color.WHITE,
              () -> BasicStroke.CAP_ROUND, () -> BasicStroke.JOIN_ROUND);
    }
}
