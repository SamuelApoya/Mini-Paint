package core;

import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.image.BufferedImage;
import javax.swing.*;

public class ImageCanvasSurface implements PixelSurface {
    private final JComponent hostComponent;
    private BufferedImage canvasImage;

    public ImageCanvasSurface(JComponent hostComponent) {
        this.hostComponent = hostComponent;
        ensureCanvasImage();
        hostComponent.addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent event) {
                ensureCanvasImage();
            }
        });
    }

    public JComponent getOwner() { return hostComponent; }

    private void ensureCanvasImage() {
        int width = Math.max(1, hostComponent.getWidth());
        int height = Math.max(1, hostComponent.getHeight());
        if (canvasImage == null || canvasImage.getWidth() != width || canvasImage.getHeight() != height) {
            BufferedImage resizedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = resizedImage.createGraphics();
            if (canvasImage != null) {
                g2d.drawImage(canvasImage, 0, 0, null);
            } else {
                g2d.setColor(Color.WHITE);
                g2d.fillRect(0, 0, width, height);
            }
            g2d.dispose();
            canvasImage = resizedImage;
        }
    }

    @Override
    public void withGraphics(java.util.function.Consumer<Graphics2D> graphicsConsumer) {
        ensureCanvasImage();
        Graphics2D g2d = canvasImage.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        try { graphicsConsumer.accept(g2d); }
        finally { g2d.dispose(); }
    }

    @Override
    public void repaintSurface() {
        hostComponent.repaint();
    }

    @Override
    public Dimension getSize() {
        ensureCanvasImage();
        return new Dimension(canvasImage.getWidth(), canvasImage.getHeight());
    }

    public void paintTo(Graphics graphics) {
        ensureCanvasImage();
        graphics.drawImage(canvasImage, 0, 0, null);
    }

    @Override
    public BufferedImage getImage() {
        ensureCanvasImage();
        return canvasImage;
    }

    @Override
    public void setImage(BufferedImage newImage) {
        if (newImage == null) return;
        canvasImage = deepCopy(newImage);
        repaintSurface();
    }

    public CanvasMemento createMemento() {
        ensureCanvasImage();
        return new CanvasMemento(deepCopy(canvasImage));
    }

    public void restore(CanvasMemento memento) {
        if (memento == null || memento.getImage() == null) return;
        setImage(memento.getImage());
    }

    private static BufferedImage deepCopy(BufferedImage source) {
        BufferedImage copy = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = copy.createGraphics();
        g2d.drawImage(source, 0, 0, null);
        g2d.dispose();
        return copy;
    }
}
