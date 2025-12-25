package ui;

import core.CanvasMemento;
import core.History;
import core.ImageCanvasSurface;
import core.ToolController;
import core.ToolRegistry;
import java.awt.*;
import java.awt.event.*;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import javax.swing.*;
import tool.Tool;

public class CanvasPanel extends JPanel {
    private final ImageCanvasSurface drawingSurface;
    private final ToolController toolController;
    private final ToolRegistry toolRegistry;

    private final History canvasHistory = new History(50);

    private final PropertyChangeSupport historyChangeSupport = new PropertyChangeSupport(this);

    public CanvasPanel(ToolRegistry toolRegistry) {
        setBackground(Color.WHITE);
        this.toolRegistry = toolRegistry;
        this.drawingSurface = new ImageCanvasSurface(this);
        this.toolController = new ToolController(drawingSurface);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent mouseEvent) {
                // snapshot BEFORE mutating
                canvasHistory.snapshotForUndo(drawingSurface.createMemento());
        
                historyChangeSupport.firePropertyChange("history", null, null);

                toolController.onPress(mouseEvent.getPoint());
            }

            @Override
            public void mouseReleased(MouseEvent mouseEvent) {
                toolController.onRelease(mouseEvent.getPoint());
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent mouseEvent) {
                toolController.onDrag(mouseEvent.getPoint());
            }
        });

        bindKeyboardShortcuts();
    }

    public void setTool(String toolName) {
        Tool selectedTool = toolRegistry.create(toolName);
        toolController.setTool(selectedTool);
    }

    public ImageCanvasSurface getSurface() {
        return drawingSurface;
    }

    @Override
    protected void paintComponent(Graphics componentGraphics) {
        super.paintComponent(componentGraphics);
        drawingSurface.paintTo(componentGraphics);
        Graphics2D overlayGraphicsContext = (Graphics2D) componentGraphics.create();
        overlayGraphicsContext.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        toolController.paintOverlay(overlayGraphicsContext);
        overlayGraphicsContext.dispose();
    }

    // Undo/Redo (keyboard)
    private void bindKeyboardShortcuts() {
        InputMap keyboardInputMap = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        ActionMap keyboardActionMap = getActionMap();
        int menuShortcutMask = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();

        keyboardInputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_Z, menuShortcutMask), "undo");
        keyboardInputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_Y, menuShortcutMask), "redo");
        keyboardInputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_Z, menuShortcutMask | InputEvent.SHIFT_DOWN_MASK), "redo");

        keyboardActionMap.put("undo", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent undoActionEvent) { performUndo(); }
        });

        keyboardActionMap.put("redo", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent redoActionEvent) { performRedo(); }
        });
    }

    // Undo/Redo
    public void performUndo() {
        CanvasMemento previousCanvasState = canvasHistory.popUndo();
        if (previousCanvasState == null) return;

        canvasHistory.pushRedo(drawingSurface.createMemento());
        drawingSurface.restore(previousCanvasState);
        repaint();

        historyChangeSupport.firePropertyChange("history", null, null);
    }

    public void performRedo() {
        CanvasMemento nextCanvasState = canvasHistory.popRedo();
        if (nextCanvasState == null) return;

        canvasHistory.pushUndo(drawingSurface.createMemento());
        drawingSurface.restore(nextCanvasState);
        repaint();

        historyChangeSupport.firePropertyChange("history", null, null);
    }

    public boolean canUndo() { return canvasHistory.canUndo(); }
    public boolean canRedo() { return canvasHistory.canRedo(); }

    public void addHistoryListener(PropertyChangeListener listener) {
        historyChangeSupport.addPropertyChangeListener("history", listener);
    }
    public void removeHistoryListener(PropertyChangeListener listener) {
        historyChangeSupport.removePropertyChangeListener("history", listener);
    }
}
