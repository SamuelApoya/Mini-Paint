package tool;

import core.CanvasSurface;
import core.ImageCanvasSurface;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.function.Supplier;

public class TextTool extends Tool {
    private final Supplier<Color> textColorProvider;
    private final Supplier<Float> textSizeProvider;

    public TextTool(Supplier<Color> textColorProvider, Supplier<Float> textSizeProvider) {
        this.textColorProvider = textColorProvider;
        this.textSizeProvider = textSizeProvider;
    }

    @Override
    public void onPress(CanvasSurface targetSurface, Point clickPoint) {
        if (!(targetSurface instanceof ImageCanvasSurface)) return;
        ImageCanvasSurface imageCanvasSurface = (ImageCanvasSurface) targetSurface;
        JComponent canvasOwnerComponent = imageCanvasSurface.getOwner();
        if (canvasOwnerComponent.getLayout() != null) canvasOwnerComponent.setLayout(null);

        // If clicked an existing box, just select it.
        TextBox clickedTextBox = findTextBoxAtPoint(canvasOwnerComponent, clickPoint);
        if (clickedTextBox != null) {
            clickedTextBox.requestFocusInWindow();
            canvasOwnerComponent.setComponentZOrder(clickedTextBox, 0);
            canvasOwnerComponent.repaint();
            return;
        }

        // Otherwise create a new box and start editing
        int fontSizeInPixels = Math.max(8, Math.round(textSizeProvider.get()));
        Font textBoxFont = new Font("SansSerif", Font.PLAIN, fontSizeInPixels * 3 / 2);

        TextBox newTextBox = new TextBox(textColorProvider, () -> textBoxFont);
        Dimension preferredTextBoxSize = newTextBox.getPreferredSize();
        newTextBox.setBounds(
            clickPoint.x, 
            clickPoint.y, 
            Math.max(80, preferredTextBoxSize.width), 
            Math.max(preferredTextBoxSize.height, 22)
        );
        canvasOwnerComponent.add(newTextBox);
        canvasOwnerComponent.setComponentZOrder(newTextBox, 0);
        newTextBox.startEditing();
        canvasOwnerComponent.repaint();
    }

    @Override 
    public void onDrag(CanvasSurface drawingSurface, Point dragFromPoint, Point dragToPoint) { }
    
    @Override 
    public void onRelease(CanvasSurface drawingSurface, Point releasePoint) { }
    
    @Override 
    public void paintOverlay(Graphics2D overlayGraphicsContext) { }

    private static TextBox findTextBoxAtPoint(JComponent parentContainer, Point targetPoint) {
        Component[] childComponents = parentContainer.getComponents();
        for (int componentIndex = childComponents.length - 1; componentIndex >= 0; componentIndex--) {
            if (childComponents[componentIndex] instanceof TextBox textBoxComponent && 
                textBoxComponent.getBounds().contains(targetPoint)) {
                return textBoxComponent;
            }
        }
        return null;
    }

    static final class TextBox extends JComponent {
        private final Supplier<Color> textColorProvider;
        private final Supplier<Font> fontProvider;

        private String displayText = "";
        private boolean isCurrentlyEditing = false;
        private final JTextField textEditor = new JTextField();

        private boolean isDragInProgress = false;
        private Point mouseDragOffset = new Point();

        private static final float[] MARCHING_ANTS_DASH_PATTERN = {6f, 6f};
        private static final float SELECTION_OUTLINE_STROKE_WIDTH = 1.5f;
        private float marchingAntsPhase = 0f;
        private final Timer marchingAntsTimer = new Timer(120, new AbstractAction() {
            @Override 
            public void actionPerformed(ActionEvent animationEvent) {
                marchingAntsPhase = (marchingAntsPhase + 1.5f) % 12f;
                repaint();
            }
        });

        TextBox(Supplier<Color> textColorProvider, Supplier<Font> fontProvider) {
            this.textColorProvider = textColorProvider;
            this.fontProvider = fontProvider;
            setOpaque(false);
            setLayout(null);
            setFocusable(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));

            // Drag & edit (double-click)
            MouseAdapter dragAndEditHandler = new MouseAdapter() {
                @Override 
                public void mousePressed(MouseEvent mouseEvent) {
                    requestFocusInWindow();
                    mouseDragOffset = mouseEvent.getPoint();
                    isDragInProgress = true;
                    ensureMarchingAntsRunning();
                }
                
                @Override 
                public void mouseDragged(MouseEvent mouseEvent) {
                    if (!isDragInProgress) return;
                    Container parentContainer = getParent();
                    if (parentContainer == null) return;
                    Point parentRelativePoint = SwingUtilities.convertPoint(TextBox.this, mouseEvent.getPoint(), parentContainer);
                    int newXPosition = parentRelativePoint.x - mouseDragOffset.x;
                    int newYPosition = parentRelativePoint.y - mouseDragOffset.y;
                    setLocation(newXPosition, newYPosition);
                    parentContainer.repaint();
                }
                
                @Override 
                public void mouseReleased(MouseEvent mouseEvent) { 
                    isDragInProgress = false; 
                }
                
                @Override 
                public void mouseClicked(MouseEvent mouseEvent) {
                    if (mouseEvent.getClickCount() == 2) startEditing();
                }
            };
            addMouseListener(dragAndEditHandler);
            addMouseMotionListener(dragAndEditHandler);

            // Focus controls animation
            addFocusListener(new FocusAdapter() {
                @Override 
                public void focusGained(FocusEvent focusEvent) { 
                    ensureMarchingAntsRunning(); 
                    repaint(); 
                }
                
                @Override 
                public void focusLost(FocusEvent focusEvent) { 
                    maybeStopMarchingAnts(); 
                    repaint(); 
                }
            });

            // Edit: Ctrl/Cmd+E
            getInputMap(WHEN_FOCUSED).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_E, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()),
                "toggleEdit");
            getActionMap().put("toggleEdit", new AbstractAction() {
                @Override 
                public void actionPerformed(ActionEvent toggleEvent) {
                    if (isCurrentlyEditing) stopEditing(true); 
                    else startEditing();
                }
            });

            textEditor.setOpaque(false);
            textEditor.setBorder(BorderFactory.createLineBorder(new Color(0, 0, 0, 140)));
            textEditor.addActionListener(new AbstractAction() {
                @Override 
                public void actionPerformed(ActionEvent enterKeyEvent) { 
                    stopEditing(true); 
                }
            });
            textEditor.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancel");
            textEditor.getActionMap().put("cancel", new AbstractAction() {
                @Override 
                public void actionPerformed(ActionEvent escapeKeyEvent) { 
                    stopEditing(false); 
                }
            });
            textEditor.addFocusListener(new FocusAdapter() {
                @Override 
                public void focusLost(FocusEvent focusEvent) { 
                    stopEditing(true); 
                }
            });
        }

        void startEditing() {
            isCurrentlyEditing = true;
            textEditor.setText(displayText);
            textEditor.setForeground(textColorProvider.get());
            textEditor.setCaretColor(textColorProvider.get());
            textEditor.setFont(fontProvider.get());

            Dimension preferredEditorSize = calculatePreferredTextSize(displayText, textEditor.getFont());
            textEditor.setBounds(
                0, 0, 
                Math.max(80, preferredEditorSize.width), 
                Math.max(preferredEditorSize.height, 22)
            );

            removeAll();
            add(textEditor);
            revalidate();
            repaint();
            textEditor.requestFocusInWindow();
            textEditor.selectAll();
            ensureMarchingAntsRunning();
        }

        void stopEditing(boolean shouldCommitChanges) {
            if (shouldCommitChanges) displayText = textEditor.getText();
            remove(textEditor);
            isCurrentlyEditing = false;
            // keep focus on box so it stays selected
            requestFocusInWindow();
            revalidate();
            repaint();
            maybeStopMarchingAnts();
        }

        private void ensureMarchingAntsRunning() {
            if (!marchingAntsTimer.isRunning()) marchingAntsTimer.start();
        }
        
        private void maybeStopMarchingAnts() {
            if (!isCurrentlyEditing && !isFocusOwner()) marchingAntsTimer.stop();
        }

        @Override
        public Dimension getPreferredSize() {
            if (isCurrentlyEditing) return textEditor.getPreferredSize();
            Font currentFont = fontProvider.get();
            Dimension textDimensions = calculatePreferredTextSize(displayText.isEmpty() ? " " : displayText, currentFont);
            return new Dimension(textDimensions.width + 6, textDimensions.height + 6);
        }

        @Override
        protected void paintComponent(Graphics componentGraphics) {
            if (isCurrentlyEditing) {
                paintMarchingAnts((Graphics2D) componentGraphics);
                return;
            }

            Graphics2D textGraphicsContext = (Graphics2D) componentGraphics.create();
            textGraphicsContext.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Font currentFont = fontProvider.get();
            textGraphicsContext.setFont(currentFont);
            textGraphicsContext.setColor(textColorProvider.get());
            FontMetrics fontMetrics = getFontMetrics(currentFont);
            int textBaseline = fontMetrics.getAscent() + 3;
            textGraphicsContext.drawString(displayText, 3, textBaseline);
            textGraphicsContext.dispose();

            // Draw selection outline if focused (selected)
            if (isFocusOwner()) paintMarchingAnts((Graphics2D) componentGraphics);
        }

        private void paintMarchingAnts(Graphics2D selectionGraphicsContext) {
            Object originalAntialiasing = selectionGraphicsContext.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
            selectionGraphicsContext.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Shape selectionRectangle = new Rectangle(
                1, 1, 
                Math.max(1, getWidth() - 3), 
                Math.max(1, getHeight() - 3)
            );

            BasicStroke blackDashedStroke = new BasicStroke(
                SELECTION_OUTLINE_STROKE_WIDTH, 
                BasicStroke.CAP_BUTT, 
                BasicStroke.JOIN_MITER, 
                10f, 
                MARCHING_ANTS_DASH_PATTERN, 
                marchingAntsPhase
            );
            BasicStroke whiteDashedStroke = new BasicStroke(
                SELECTION_OUTLINE_STROKE_WIDTH, 
                BasicStroke.CAP_BUTT, 
                BasicStroke.JOIN_MITER, 
                10f, 
                MARCHING_ANTS_DASH_PATTERN, 
                marchingAntsPhase + MARCHING_ANTS_DASH_PATTERN[0]
            );

            selectionGraphicsContext.setStroke(blackDashedStroke);
            selectionGraphicsContext.setColor(Color.BLACK);
            selectionGraphicsContext.draw(selectionRectangle);

            selectionGraphicsContext.setStroke(whiteDashedStroke);
            selectionGraphicsContext.setColor(Color.WHITE);
            selectionGraphicsContext.draw(selectionRectangle);

            selectionGraphicsContext.setRenderingHint(RenderingHints.KEY_ANTIALIASING, originalAntialiasing);
        }

        private static Dimension calculatePreferredTextSize(String textToMeasure, Font textFont) {
            JLabel measurementProbe = new JLabel(textToMeasure);
            measurementProbe.setFont(textFont);
            Dimension probeDimensions = measurementProbe.getPreferredSize();
            return new Dimension(probeDimensions.width + 2, probeDimensions.height);
        }
    }
}