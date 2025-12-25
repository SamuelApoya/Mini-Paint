package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

/** Lightweight, scalable vector icons*/
public final class VectorIcons {
    private VectorIcons() {}

    public static Icon of(String iconIdentifier, int iconSize) {
        return new PaintedIcon(iconSize, (Graphics2D graphicsContext, int drawingSize) -> {
            graphicsContext.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            float strokeWidth = Math.max(1f, drawingSize / 12f);
            graphicsContext.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            Color foregroundColor = UIManager.getColor("Label.foreground");
            if (foregroundColor == null) foregroundColor = new Color(40, 40, 40);
            graphicsContext.setColor(foregroundColor);

            switch (iconIdentifier.toLowerCase()) {
                case "selection" -> paintSelectionIcon(graphicsContext, drawingSize);
                case "brush"     -> paintBrushIcon(graphicsContext, drawingSize);
                case "pencil"    -> paintPencilIcon(graphicsContext, drawingSize);
                case "eraser"    -> paintEraserIcon(graphicsContext, drawingSize);
                case "line"      -> paintLineIcon(graphicsContext, drawingSize);
                case "rectangle" -> paintRectangleIcon(graphicsContext, drawingSize);
                case "circle"    -> paintCircleIcon(graphicsContext, drawingSize);
                case "text"      -> paintTextIcon(graphicsContext, drawingSize);
                case "fill"      -> paintFillIcon(graphicsContext, drawingSize);
                case "save"      -> paintSaveIcon(graphicsContext, drawingSize);
                case "print"     -> paintPrintIcon(graphicsContext, drawingSize);
                case "undo"      -> paintUndoIcon(graphicsContext, drawingSize);
                case "redo"      -> paintRedoIcon(graphicsContext, drawingSize);
                default          -> paintFallbackIcon(graphicsContext, drawingSize, iconIdentifier);
            }
        });
    }

    // painters
    private static void paintSelectionIcon(Graphics2D graphicsContext, int iconSize) {
        float selectionPadding = iconSize * 0.15f;
        float selectionWidth = iconSize - 2 * selectionPadding;
        float dashLength = Math.max(2f, iconSize / 8f);
        Stroke originalStroke = graphicsContext.getStroke();
        graphicsContext.setStroke(new BasicStroke(Math.max(1f, iconSize/15f), BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                                    10f, new float[]{dashLength, dashLength}, 0f));
        graphicsContext.draw(new Rectangle2D.Float(selectionPadding, selectionPadding, selectionWidth, selectionWidth));
        graphicsContext.setStroke(originalStroke);
    }

    private static void paintBrushIcon(Graphics2D graphicsContext, int iconSize) {
        float brushPadding = iconSize * 0.18f;
        Path2D brushHandle = new Path2D.Float();
        brushHandle.moveTo(brushPadding, iconSize - brushPadding);
        brushHandle.curveTo(iconSize*0.35, iconSize*0.75, iconSize*0.55, iconSize*0.65, iconSize*0.75, iconSize*0.45);
        graphicsContext.draw(brushHandle);
        graphicsContext.fill(new RoundRectangle2D.Float(iconSize*0.70f, iconSize*0.25f, iconSize*0.20f, iconSize*0.20f, iconSize*0.08f, iconSize*0.08f));
    }

    private static void paintPencilIcon(Graphics2D graphicsContext, int iconSize) {
        AffineTransform originalTransform = graphicsContext.getTransform();
        graphicsContext.rotate(-Math.PI/6, iconSize/2.0, iconSize/2.0);
        float pencilWidth = iconSize*0.55f, pencilHeight = iconSize*0.20f, pencilX = (iconSize - pencilWidth)/2f, pencilY = (iconSize - pencilHeight)/2f;
        graphicsContext.draw(new RoundRectangle2D.Float(pencilX, pencilY, pencilWidth, pencilHeight, iconSize*0.08f, iconSize*0.08f));
        graphicsContext.draw(new Polygon(new int[]{(int)(pencilX+pencilWidth), (int)(pencilX+pencilWidth+iconSize*0.18f), (int)(pencilX+pencilWidth)},
                           new int[]{(int)(pencilY), (int)(pencilY+pencilHeight/2f), (int)(pencilY+pencilHeight)}, 3));
        graphicsContext.setTransform(originalTransform);
    }

    private static void paintEraserIcon(Graphics2D graphicsContext, int iconSize) {
        AffineTransform originalTransform = graphicsContext.getTransform();
        graphicsContext.rotate(-Math.PI/9, iconSize/2.0, iconSize/2.0);
        graphicsContext.draw(new RoundRectangle2D.Float(iconSize*0.20f, iconSize*0.40f, iconSize*0.60f, iconSize*0.28f, iconSize*0.10f, iconSize*0.10f));
        graphicsContext.drawLine((int)(iconSize*0.45f), (int)(iconSize*0.40f), (int)(iconSize*0.55f), (int)(iconSize*0.68f));
        graphicsContext.setTransform(originalTransform);
    }

    private static void paintLineIcon(Graphics2D graphicsContext, int iconSize) {
        graphicsContext.drawLine((int)(iconSize*0.2), (int)(iconSize*0.75), (int)(iconSize*0.8), (int)(iconSize*0.25));
    }

    private static void paintRectangleIcon(Graphics2D graphicsContext, int iconSize) {
        graphicsContext.draw(new RoundRectangle2D.Float(iconSize*0.2f, iconSize*0.2f, iconSize*0.6f, iconSize*0.6f, iconSize*0.10f, iconSize*0.10f));
    }

    private static void paintCircleIcon(Graphics2D graphicsContext, int iconSize) {
        graphicsContext.draw(new Ellipse2D.Float(iconSize*0.2f, iconSize*0.2f, iconSize*0.6f, iconSize*0.6f));
    }

    private static void paintTextIcon(Graphics2D graphicsContext, int iconSize) {
        Font textIconFont = graphicsContext.getFont().deriveFont(Font.BOLD, iconSize * 0.8f);
        graphicsContext.setFont(textIconFont);
        FontMetrics textFontMetrics = graphicsContext.getFontMetrics();
        String textCharacter = "T";
        int textX = (iconSize - textFontMetrics.stringWidth(textCharacter)) / 2;
        int textY = (iconSize - textFontMetrics.getHeight()) / 2 + textFontMetrics.getAscent();
        graphicsContext.drawString(textCharacter, textX, textY);
    }

    private static void paintFillIcon(Graphics2D graphicsContext, int iconSize) {
        Path2D fillBucket = new Path2D.Float();
        fillBucket.moveTo(iconSize*0.25, iconSize*0.30);
        fillBucket.lineTo(iconSize*0.55, iconSize*0.30);
        fillBucket.lineTo(iconSize*0.70, iconSize*0.55);
        fillBucket.lineTo(iconSize*0.40, iconSize*0.55);
        fillBucket.closePath();
        graphicsContext.draw(fillBucket);
        graphicsContext.draw(new QuadCurve2D.Float(iconSize*0.62f, iconSize*0.58f, iconSize*0.80f, iconSize*0.75f, iconSize*0.62f, iconSize*0.88f));
    }

    private static void paintSaveIcon(Graphics2D graphicsContext, int iconSize) {
        graphicsContext.draw(new RoundRectangle2D.Float(iconSize*0.18f, iconSize*0.18f, iconSize*0.64f, iconSize*0.64f, iconSize*0.08f, iconSize*0.08f));
        graphicsContext.draw(new Rectangle2D.Float(iconSize*0.30f, iconSize*0.25f, iconSize*0.34f, iconSize*0.16f));
        graphicsContext.drawLine((int)(iconSize*0.28f), (int)(iconSize*0.52f), (int)(iconSize*0.72f), (int)(iconSize*0.52f));
    }

    private static void paintPrintIcon(Graphics2D graphicsContext, int iconSize) {
        graphicsContext.draw(new Rectangle2D.Float(iconSize*0.28f, iconSize*0.18f, iconSize*0.44f, iconSize*0.18f)); // top
        graphicsContext.draw(new RoundRectangle2D.Float(iconSize*0.18f, iconSize*0.40f, iconSize*0.64f, iconSize*0.28f, iconSize*0.10f, iconSize*0.10f)); // body
        graphicsContext.draw(new Rectangle2D.Float(iconSize*0.30f, iconSize*0.55f, iconSize*0.40f, iconSize*0.22f)); // paper
    }

    private static void paintUndoIcon(Graphics2D graphicsContext, int iconSize) {
        Path2D undoArrowPath = new Path2D.Float();
        undoArrowPath.moveTo(iconSize*0.30, iconSize*0.40);
        undoArrowPath.lineTo(iconSize*0.15, iconSize*0.30);
        undoArrowPath.lineTo(iconSize*0.30, iconSize*0.20);
        graphicsContext.draw(undoArrowPath);
        graphicsContext.draw(new Arc2D.Float(iconSize*0.20f, iconSize*0.20f, iconSize*0.60f, iconSize*0.60f, 140, 220, Arc2D.OPEN));
    }

    private static void paintRedoIcon(Graphics2D graphicsContext, int iconSize) {
        Path2D redoArrowPath = new Path2D.Float();
        redoArrowPath.moveTo(iconSize*0.70, iconSize*0.40);
        redoArrowPath.lineTo(iconSize*0.85, iconSize*0.30);
        redoArrowPath.lineTo(iconSize*0.70, iconSize*0.20);
        graphicsContext.draw(redoArrowPath);
        graphicsContext.draw(new Arc2D.Float(iconSize*0.20f, iconSize*0.20f, iconSize*0.60f, iconSize*0.60f, 20, -220, Arc2D.OPEN));
    }

    private static void paintFallbackIcon(Graphics2D graphicsContext, int iconSize, String iconIdentifier) {
        String fallbackCharacter = iconIdentifier.isEmpty() ? "?" : iconIdentifier.substring(0,1).toUpperCase();
        Font fallbackFont = graphicsContext.getFont().deriveFont(Font.BOLD, iconSize * 0.75f);
        graphicsContext.setFont(fallbackFont);
        FontMetrics fallbackFontMetrics = graphicsContext.getFontMetrics();
        int fallbackX = (iconSize - fallbackFontMetrics.stringWidth(fallbackCharacter)) / 2;
        int fallbackY = (iconSize - fallbackFontMetrics.getHeight()) / 2 + fallbackFontMetrics.getAscent();
        graphicsContext.drawString(fallbackCharacter, fallbackX, fallbackY);
    }

    private interface IconPainter { 
        void paint(Graphics2D graphicsContext, int iconSize); 
    }

    private static final class PaintedIcon implements Icon {
        private final int iconSize;
        private final IconPainter iconPainter;
        
        PaintedIcon(int iconSize, IconPainter iconPainter) {
            this.iconSize = iconSize;
            this.iconPainter = iconPainter;
        }
        
        @Override 
        public void paintIcon(Component parentComponent, Graphics componentGraphics, int xPosition, int yPosition) {
            Graphics2D iconGraphicsContext = (Graphics2D) componentGraphics.create();
            iconGraphicsContext.translate(xPosition, yPosition);
            iconPainter.paint(iconGraphicsContext, iconSize);
            iconGraphicsContext.dispose();
        }
        
        @Override 
        public int getIconWidth()  { return iconSize; }
        
        @Override 
        public int getIconHeight() { return iconSize; }
    }
}