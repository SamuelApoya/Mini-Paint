package ui;

import tool.BrushSettings;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import java.awt.*;

public class SizeControlPanel extends JPanel {

    public SizeControlPanel(BrushSettings brushSettings) {
        setOpaque(false);
        setLayout(new FlowLayout(FlowLayout.LEFT, 4, 6));

        JLabel sizeLabel = new JLabel("Size");
        sizeLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));

        JSlider brushSizeSlider = new JSlider(1, 50, Math.round(brushSettings.getSize()));
        brushSizeSlider.setPaintTicks(false);
        brushSizeSlider.setPaintLabels(false);
        brushSizeSlider.setFocusable(false);
        brushSizeSlider.setPreferredSize(new Dimension(220, 22));
        brushSizeSlider.addChangeListener((ChangeEvent sizeChangeEvent) -> {
            JSlider sliderSource = (JSlider) sizeChangeEvent.getSource();
            brushSettings.setSize(sliderSource.getValue());
        });

        add(sizeLabel);
        add(brushSizeSlider);
    }

    public static JComponent compact(BrushSettings brushSettings) {
        JPanel compactSizePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        compactSizePanel.setOpaque(false);

        JLabel compactSizeLabel = new JLabel("Size");
        compactSizeLabel.setFont(compactSizeLabel.getFont().deriveFont(10f));
        compactSizeLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 3));

        JSlider compactBrushSizeSlider = new JSlider(1, 50, Math.round(brushSettings.getSize()));
        compactBrushSizeSlider.setFocusable(false);
        
        compactBrushSizeSlider.setPreferredSize(new Dimension(188, 13));
        compactBrushSizeSlider.addChangeListener((ChangeEvent compactSizeChangeEvent) -> {
            JSlider compactSliderSource = (JSlider) compactSizeChangeEvent.getSource();
            brushSettings.setSize(compactSliderSource.getValue());
        });

        compactSizePanel.add(compactSizeLabel);
        compactSizePanel.add(compactBrushSizeSlider);
        return compactSizePanel;
    }
}