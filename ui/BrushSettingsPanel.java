package ui;

import tool.BrushSettings;
import javax.swing.*;
import java.awt.*;

public class BrushSettingsPanel extends JPanel {
    public BrushSettingsPanel(BrushSettings brushSettings) {
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createTitledBorder("Brush"));

        GridBagConstraints layoutConstraints = new GridBagConstraints();
        layoutConstraints.insets = new Insets(4, 4, 4, 4);

        // Size
        layoutConstraints.gridx = 0; 
        layoutConstraints.gridy = 0; 
        layoutConstraints.anchor = GridBagConstraints.WEST;
        add(new JLabel("Size"), layoutConstraints);

        JSlider brushSizeSlider = new JSlider(1, 50, Math.round(brushSettings.getSize()));
        brushSizeSlider.addChangeListener(sizeChangeEvent -> {
            JSlider sliderSource = (JSlider) sizeChangeEvent.getSource();
            brushSettings.setSize(sliderSource.getValue());
        });
        layoutConstraints.gridx = 1; 
        layoutConstraints.weightx = 1; 
        layoutConstraints.fill = GridBagConstraints.HORIZONTAL;
        add(brushSizeSlider, layoutConstraints);

        // Tip
        layoutConstraints.gridx = 0; 
        layoutConstraints.gridy = 1; 
        layoutConstraints.weightx = 0; 
        layoutConstraints.fill = GridBagConstraints.NONE;
        add(new JLabel("Tip"), layoutConstraints);

        JComboBox<BrushSettings.Tip> brushTipComboBox = new JComboBox<>(BrushSettings.Tip.values());
        brushTipComboBox.setSelectedItem(brushSettings.getTip());
        brushTipComboBox.addActionListener(tipSelectionEvent -> {
            @SuppressWarnings("unchecked")
            JComboBox<BrushSettings.Tip> comboBoxSource = (JComboBox<BrushSettings.Tip>) tipSelectionEvent.getSource();
            brushSettings.setTip((BrushSettings.Tip) comboBoxSource.getSelectedItem());
        });
        layoutConstraints.gridx = 1;
        add(brushTipComboBox, layoutConstraints);
    }
}