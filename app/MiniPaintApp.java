package app;

import core.CurrentColor;
import core.ToolRegistry;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;
import tool.*;
import ui.CanvasPanel;
import ui.ColorStripPanel;
import ui.SizeControlPanel;
import ui.VectorIcons;

public class MiniPaintApp extends JFrame {

    private static final String DEFAULT_TOOL = "Brush";
    private final Map<String, JButton> buttons = new LinkedHashMap<>();

    public MiniPaintApp() {
        setTitle("SOLID Mini Paint");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);

        CurrentColor currentColor = new CurrentColor(Color.BLACK);
        BrushSettings brushSettings = new BrushSettings();

        // Register tools
        ToolRegistry registry = new ToolRegistry();
        registry.register("Selection", SelectionTool::new);
        registry.register("Brush", () -> new BrushTool(
                brushSettings::getSize, currentColor::get, brushSettings::getCap));
        registry.register("Pencil", () -> new PencilTool(
                brushSettings::getSize, currentColor::get));
        registry.register("Eraser", () -> new EraserTool(brushSettings::getSize));
        registry.register("Line", () -> new LineTool(currentColor::get, brushSettings::getSize));
        registry.register("Rectangle", () -> new RectangleTool(currentColor::get, brushSettings::getSize));
        registry.register("Circle", () -> new CircleTool(currentColor::get, brushSettings::getSize));
        registry.register("Text", () -> new TextTool(currentColor::get, brushSettings::getSize));
        registry.register("Fill", () -> new FillTool(currentColor::get));
        registry.register("Save", SaveTool::new);
        registry.register("Print", PrintTool::new);

        CanvasPanel canvasPanel = new CanvasPanel(registry);

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));

        // Row 1: tools (left) + color strip (right)
        JPanel row1 = new JPanel(new BorderLayout());
        row1.setOpaque(false);

        JPanel toolsBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        toolsBar.setOpaque(false);

        for (String toolName : registry.toolNames()) {
            JButton btn = new JButton(toolName, VectorIcons.of(toolName, 16));
            styleToolButton(btn);
            btn.putClientProperty("tool", toolName);
            btn.addActionListener(evt -> handleToolClick(evt, canvasPanel, registry));
            buttons.put(toolName, btn);
            toolsBar.add(btn);
        }

        row1.add(toolsBar, BorderLayout.CENTER);
        row1.add(new ColorStripPanel(currentColor), BorderLayout.EAST);

        // Row 2: Undo/Redo + slider
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        row2.setOpaque(false);

        JButton undoBtn = new JButton("Undo", VectorIcons.of("Undo", 16));
        styleToolButton(undoBtn);
        undoBtn.setToolTipText("Undo (Ctrl/Cmd+Z)");
        undoBtn.addActionListener(evt -> {
            evt.getWhen();
            canvasPanel.performUndo();
        });

        JButton redoBtn = new JButton("Redo", VectorIcons.of("Redo", 16));
        styleToolButton(redoBtn);
        redoBtn.setToolTipText("Redo (Ctrl/Cmd+Y or Shift+Ctrl/Cmd+Z)");
        redoBtn.addActionListener(evt -> {
            evt.getWhen();
            canvasPanel.performRedo();
        });

        Timer stateTimer = new Timer(200, evt -> {
            evt.getWhen(); // mark evt as used
            undoBtn.setEnabled(canvasPanel.canUndo());
            redoBtn.setEnabled(canvasPanel.canRedo());
        });
        stateTimer.start();

        row2.add(undoBtn);
        row2.add(redoBtn);
        row2.add(SizeControlPanel.compact(brushSettings));

        row1.setAlignmentX(Component.LEFT_ALIGNMENT);
        row2.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(row1);
        header.add(row2);

        add(header, BorderLayout.NORTH);
        add(canvasPanel, BorderLayout.CENTER);

        // Default tool selection
        canvasPanel.setTool(DEFAULT_TOOL);
        JButton defaultBtn = buttons.get(DEFAULT_TOOL);
        if (defaultBtn != null) defaultBtn.setEnabled(false);
    }

    private void handleToolClick(ActionEvent evt, CanvasPanel canvasPanel, ToolRegistry registry) {
        Object src = evt.getSource();
        if (!(src instanceof JButton)) return;
        JButton btn = (JButton) src;
        Object prop = btn.getClientProperty("tool");
        if (!(prop instanceof String)) return;

        String toolName = (String) prop;

        // One-click actions for Save/Print
        if ("Save".equals(toolName)) {
            registry.create("Save").onPress(canvasPanel.getSurface(), new Point(0, 0));
            return;
        }
        if ("Print".equals(toolName)) {
            registry.create("Print").onPress(canvasPanel.getSurface(), new Point(0, 0));
            return;
        }

        canvasPanel.setTool(toolName);
        for (JButton b : buttons.values()) b.setEnabled(true);
        btn.setEnabled(false);
    }

    private static void styleToolButton(JButton b) {
        b.setFont(b.getFont().deriveFont(Font.PLAIN, 10f));
        b.setMargin(new Insets(1, 5, 1, 5));
        b.setIconTextGap(3);
        b.setFocusPainted(false);
        b.putClientProperty("JComponent.sizeVariant", "small");
        b.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        b.setOpaque(false);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MiniPaintApp().setVisible(true));
    }
}
