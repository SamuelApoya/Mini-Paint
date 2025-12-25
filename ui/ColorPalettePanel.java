package ui;

import core.CurrentColor;
import javax.swing.*;
import java.awt.*;

public class ColorPalettePanel extends JPanel {
    private static final Color[] PREDEFINED_COLOR_SWATCHES = {
        Color.BLACK, Color.DARK_GRAY, Color.GRAY, Color.LIGHT_GRAY, Color.WHITE,
        new Color(0xE53935), new Color(0xD81B60), new Color(0x8E24AA),
        new Color(0x3949AB), new Color(0x1E88E5), new Color(0x00897B),
        new Color(0x43A047), new Color(0xFDD835), new Color(0xFB8C00), new Color(0x6D4C41)
    };

    public ColorPalettePanel(CurrentColor currentColorTracker) {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Color"));

        JPanel colorSwatchGrid = new JPanel(new GridLayout(3, 5, 6, 6));
        ButtonGroup colorSwatchButtonGroup = new ButtonGroup();

        for (int swatchIndex = 0; swatchIndex < PREDEFINED_COLOR_SWATCHES.length; swatchIndex++) {
            ColorSwatch colorSwatchButton = new ColorSwatch(PREDEFINED_COLOR_SWATCHES[swatchIndex]);
            if (swatchIndex == 0) colorSwatchButton.setSelected(true);
            colorSwatchButton.addActionListener(swatchClickEvent -> {
                ColorSwatch clickedSwatch = (ColorSwatch) swatchClickEvent.getSource();
                currentColorTracker.set(clickedSwatch.getSwatchColor());
            });
            colorSwatchButtonGroup.add(colorSwatchButton);
            colorSwatchGrid.add(colorSwatchButton);
        }
        add(colorSwatchGrid, BorderLayout.CENTER);

        JButton moreColorsButton = new JButton("More…");
        moreColorsButton.addActionListener(moreColorsClickEvent -> {
            Component parentComponent = (Component) moreColorsClickEvent.getSource();
            Color userChosenColor = JColorChooser.showDialog(
                SwingUtilities.getWindowAncestor(parentComponent), "Choose Color", currentColorTracker.get());
            if (userChosenColor != null) {
                currentColorTracker.set(userChosenColor);
                colorSwatchButtonGroup.clearSelection();
            }
        });
        add(moreColorsButton, BorderLayout.SOUTH);
    }

    // Self-painted swatch
    private static final class ColorSwatch extends JToggleButton {
        private final Color swatchColor;

        ColorSwatch(Color swatchColor) {
            this.swatchColor = swatchColor;
            setPreferredSize(new Dimension(28, 28));
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
            setToolTipText("#" + String.format("%06X", swatchColor.getRGB() & 0xFFFFFF));
        }

        Color getSwatchColor() { 
            return swatchColor; 
        }

        @Override
        protected void paintComponent(Graphics componentGraphics) {
            Graphics2D swatchGraphicsContext = (Graphics2D) componentGraphics.create();
            swatchGraphicsContext.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int componentWidth = getWidth();
            int componentHeight = getHeight();
            swatchGraphicsContext.setColor(getBackground());
            swatchGraphicsContext.fillRect(0, 0, componentWidth, componentHeight);

            int swatchPadding = 3;
            int swatchRectangleWidth = componentWidth - swatchPadding * 2;
            int swatchRectangleHeight = componentHeight - swatchPadding * 2;

            swatchGraphicsContext.setColor(swatchColor);
            swatchGraphicsContext.fillRoundRect(swatchPadding, swatchPadding, swatchRectangleWidth, swatchRectangleHeight, 6, 6);

            swatchGraphicsContext.setColor(Color.DARK_GRAY);
            swatchGraphicsContext.drawRoundRect(swatchPadding, swatchPadding, swatchRectangleWidth - 1, swatchRectangleHeight - 1, 6, 6);

            if (isSelected()) {
                swatchGraphicsContext.setStroke(new BasicStroke(2f));
                swatchGraphicsContext.setColor(new Color(0, 0, 0, 180));
                swatchGraphicsContext.drawRoundRect(
                    swatchPadding - 1, 
                    swatchPadding - 1, 
                    swatchRectangleWidth + 1, 
                    swatchRectangleHeight + 1, 
                    8, 8
                );
            }

            swatchGraphicsContext.dispose();
        }
    }
}