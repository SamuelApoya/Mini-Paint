package tool;

import core.CanvasSurface;
import core.ImageCanvasSurface;
import core.PixelSurface;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.*;

public class SaveTool extends Tool {

    @Override
    public void onSelected(CanvasSurface targetSurface, Component parentComponent) {
        JComponent componentToSave = (targetSurface instanceof ImageCanvasSurface)
                ? ((ImageCanvasSurface) targetSurface).getOwner()
                : null;

        BufferedImage imageToSave;
        if (componentToSave != null) {
            imageToSave = new BufferedImage(Math.max(1, componentToSave.getWidth()),
                                          Math.max(1, componentToSave.getHeight()),
                                          BufferedImage.TYPE_INT_ARGB);
            Graphics2D componentGraphicsContext = imageToSave.createGraphics();
            componentToSave.printAll(componentGraphicsContext);
            componentGraphicsContext.dispose();
        } else if (targetSurface instanceof PixelSurface pixelSurface) {
            imageToSave = pixelSurface.getImage();
        } else {
            JOptionPane.showMessageDialog(parentComponent, "Nothing to save.", "Save", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Image");
        fileChooser.setSelectedFile(new File("minipaint.png"));
        if (fileChooser.showSaveDialog(parentComponent) == JFileChooser.APPROVE_OPTION) {
            try {
                ImageIO.write(imageToSave, "PNG", fileChooser.getSelectedFile());
            } catch (IOException saveException) {
                JOptionPane.showMessageDialog(parentComponent, "Save failed: " + saveException.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    @Override
    public void onPress(CanvasSurface targetSurface, Point clickPoint) {
        onSelected(targetSurface, null);
    }

    @Override 
    public void onDrag(CanvasSurface drawingSurface, Point dragStartPoint, Point dragEndPoint) {}
    
    @Override 
    public void onRelease(CanvasSurface drawingSurface, Point releasePoint) {}
    
    @Override 
    public void paintOverlay(Graphics2D overlayGraphicsContext) {}
}