package core;

import java.awt.image.BufferedImage;

public interface PixelSurface extends CanvasSurface {
    BufferedImage getImage();
    void setImage(BufferedImage image);
}
