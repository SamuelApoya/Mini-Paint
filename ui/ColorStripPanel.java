package ui;

import core.CurrentColor;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class ColorStripPanel extends JPanel {
    private static final int COLOR_SWATCH_SIZE = 22;
    private static final int COLOR_SWATCH_PADDING = 2;
    private static final int ROUNDED_CORNER_ARC = 6;
    private static final int GRID_ROWS = 2;
    private static final int HORIZONTAL_GAP = 6;
    private static final int VERTICAL_GAP = 4;

    private static final Color[] AVAILABLE_COLOR_SWATCHES = {
        Color.BLACK, Color.DARK_GRAY, Color.GRAY, Color.LIGHT_GRAY, Color.WHITE,
        new Color(0xE53935), new Color(0xD81B60), new Color(0x8E24AA),
        new Color(0x3949AB), new Color(0x1E88E5), new Color(0x00897B),
        new Color(0x43A047), new Color(0xFDD835), new Color(0xFB8C00), new Color(0x6D4C41),
        new Color(0x1B5E20), new Color(0x0D47A1)
    };

    public ColorStripPanel(CurrentColor currentColorTracker) {
        setOpaque(false);
        setLayout(new BorderLayout(HORIZONTAL_GAP, 0));

        JPanel colorSwatchGrid = new JPanel();
        colorSwatchGrid.setOpaque(false);
        int gridColumns = (int) Math.ceil(AVAILABLE_COLOR_SWATCHES.length / (double) GRID_ROWS);
        colorSwatchGrid.setLayout(new GridLayout(GRID_ROWS, gridColumns, HORIZONTAL_GAP, VERTICAL_GAP));

        ButtonGroup colorSwatchButtonGroup = new ButtonGroup();
        for (int swatchIndex = 0; swatchIndex < AVAILABLE_COLOR_SWATCHES.length; swatchIndex++) {
            ColorSwatch colorSwatchButton = new ColorSwatch(AVAILABLE_COLOR_SWATCHES[swatchIndex], COLOR_SWATCH_SIZE);
            if (swatchIndex == 0) colorSwatchButton.setSelected(true);
            colorSwatchButton.addActionListener(swatchClickEvent -> {
                if (swatchClickEvent != null) swatchClickEvent.getWhen();
                currentColorTracker.set(colorSwatchButton.getSwatchColor());
            });
            colorSwatchButtonGroup.add(colorSwatchButton);
            colorSwatchGrid.add(colorSwatchButton);
        }

        JButton moreColorsButton = new JButton("More…");
        moreColorsButton.setMargin(new Insets(1, 6, 1, 6));
        moreColorsButton.setFocusable(false);
        moreColorsButton.addActionListener(moreColorsClickEvent -> {
            if (moreColorsClickEvent != null) moreColorsClickEvent.getWhen();
            Window parentWindow = SwingUtilities.getWindowAncestor((Component) moreColorsClickEvent.getSource());

            // Build chooser with custom preview that shows text + color box
            JColorChooser colorChooser = new JColorChooser(currentColorTracker.get());
            colorChooser.setPreviewPanel(createColorPreviewPanel());

            JDialog colorChooserDialog = JColorChooser.createDialog(
                parentWindow, "Choose Color", true, colorChooser,
                (ActionEvent confirmColorEvent) -> {
                    if (confirmColorEvent != null) confirmColorEvent.getWhen();
                    currentColorTracker.set(colorChooser.getColor());
                },
                null
            );
            colorChooserDialog.setVisible(true);
        });

        add(colorSwatchGrid, BorderLayout.CENTER);
        add(moreColorsButton, BorderLayout.EAST);
    }

    private static JComponent createColorPreviewPanel() {
        // Label
        JLabel previewLabel = new JLabel("Preview");
        previewLabel.setFont(previewLabel.getFont().deriveFont(Font.BOLD, 14f));

        JComponent colorPreviewChip = new JComponent() {
            @Override 
            protected void paintComponent(Graphics componentGraphics) {
                Graphics2D chipGraphicsContext = (Graphics2D) componentGraphics.create();
                chipGraphicsContext.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int chipWidth = getWidth();
                int chipHeight = getHeight();
                int chipPadding = 4;
                int chipArcRadius = 10;
                chipGraphicsContext.setColor(getForeground());
                chipGraphicsContext.fillRoundRect(
                    chipPadding, chipPadding, 
                    chipWidth - chipPadding * 2, chipHeight - chipPadding * 2, 
                    chipArcRadius, chipArcRadius
                );
                chipGraphicsContext.setColor(new Color(0,0,0,120));
                chipGraphicsContext.drawRoundRect(
                    chipPadding, chipPadding, 
                    chipWidth - chipPadding * 2 - 1, chipHeight - chipPadding * 2 - 1, 
                    chipArcRadius, chipArcRadius
                );
                chipGraphicsContext.dispose();
            }
        };
        colorPreviewChip.setPreferredSize(new Dimension(48, 24));

        // Wrapper forwards chooser's foreground updates to children
        JPanel previewPanelWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6)) {
            @Override 
            public void setForeground(Color newForegroundColor) {
                super.setForeground(newForegroundColor);
                previewLabel.setForeground(newForegroundColor);
                colorPreviewChip.setForeground(newForegroundColor);
                repaint();
            }
        };
        previewPanelWrapper.setOpaque(false);
        previewPanelWrapper.add(previewLabel);
        previewPanelWrapper.add(colorPreviewChip);
        return previewPanelWrapper;
    }

    // tiny toggle swatches
    private static final class ColorSwatch extends JToggleButton {
        private final Color swatchColor;
        private final int swatchSize;

        ColorSwatch(Color swatchColor, int swatchSize) {
            this.swatchColor = swatchColor;
            this.swatchSize = swatchSize;
            int totalSwatchSize = swatchSize + COLOR_SWATCH_PADDING * 2;
            setPreferredSize(new Dimension(totalSwatchSize, totalSwatchSize));
            setMinimumSize(new Dimension(totalSwatchSize, totalSwatchSize));
            setMaximumSize(new Dimension(totalSwatchSize, totalSwatchSize));
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorder(BorderFactory.createEmptyBorder(
                COLOR_SWATCH_PADDING, COLOR_SWATCH_PADDING, 
                COLOR_SWATCH_PADDING, COLOR_SWATCH_PADDING));
            setToolTipText("#" + String.format("%06X", swatchColor.getRGB() & 0xFFFFFF));
        }

        Color getSwatchColor() { 
            return swatchColor; 
        }

        @Override
        protected void paintComponent(Graphics componentGraphics) {
            Graphics2D swatchGraphicsContext = (Graphics2D) componentGraphics.create();
            swatchGraphicsContext.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int swatchXPosition = COLOR_SWATCH_PADDING;
            int swatchYPosition = COLOR_SWATCH_PADDING;
            int swatchDrawSize = swatchSize;
            
            swatchGraphicsContext.setColor(swatchColor);
            swatchGraphicsContext.fillRoundRect(
                swatchXPosition, swatchYPosition, 
                swatchDrawSize, swatchDrawSize, 
                ROUNDED_CORNER_ARC, ROUNDED_CORNER_ARC
            );

            swatchGraphicsContext.setColor(Color.DARK_GRAY);
            swatchGraphicsContext.drawRoundRect(
                swatchXPosition, swatchYPosition, 
                swatchDrawSize - 1, swatchDrawSize - 1, 
                ROUNDED_CORNER_ARC, ROUNDED_CORNER_ARC
            );

            if (isSelected()) {
                swatchGraphicsContext.setColor(new Color(0, 0, 0, 180));
                swatchGraphicsContext.setStroke(new BasicStroke(2f));
                swatchGraphicsContext.drawRoundRect(
                    swatchXPosition - 1, swatchYPosition - 1, 
                    swatchDrawSize + 1, swatchDrawSize + 1, 
                    ROUNDED_CORNER_ARC + 2, ROUNDED_CORNER_ARC + 2
                );
            }

            swatchGraphicsContext.dispose();
        }
    }
}