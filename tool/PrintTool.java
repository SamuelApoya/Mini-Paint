package tool;

import core.CanvasSurface;
import core.ImageCanvasSurface;
import core.PixelSurface;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import javax.swing.*;

public class PrintTool extends Tool {

    @Override
    public void onSelected(CanvasSurface targetSurface, Component parentComponent) {
        JComponent componentToPrint = (targetSurface instanceof ImageCanvasSurface)
                ? ((ImageCanvasSurface) targetSurface).getOwner()
                : null;

        final BufferedImage imageToPrint;
        if (componentToPrint != null) {
            imageToPrint = new BufferedImage(Math.max(1, componentToPrint.getWidth()),
                                           Math.max(1, componentToPrint.getHeight()),
                                           BufferedImage.TYPE_INT_ARGB);
            Graphics2D componentGraphicsContext = imageToPrint.createGraphics();
            componentToPrint.printAll(componentGraphicsContext);
            componentGraphicsContext.dispose();
        } else if (targetSurface instanceof PixelSurface pixelSurface) {
            imageToPrint = pixelSurface.getImage();
        } else {
            JOptionPane.showMessageDialog(parentComponent, "Nothing to print.", "Print", JOptionPane.WARNING_MESSAGE);
            return;
        }

        PrinterJob printJob = PrinterJob.getPrinterJob();
        printJob.setJobName("Mini Paint");
        printJob.setPrintable((printerGraphics, pageFormat, pageIndex) -> {
            if (pageIndex > 0) return Printable.NO_SUCH_PAGE;
            Graphics2D printGraphicsContext = (Graphics2D) printerGraphics.create();
            double printablePageWidth = pageFormat.getImageableWidth();
            double printablePageHeight = pageFormat.getImageableHeight();
            double horizontalScaleFactor = printablePageWidth / imageToPrint.getWidth();
            double verticalScaleFactor = printablePageHeight / imageToPrint.getHeight();
            double optimalScaleFactor = Math.min(horizontalScaleFactor, verticalScaleFactor);
            printGraphicsContext.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
            printGraphicsContext.scale(optimalScaleFactor, optimalScaleFactor);
            printGraphicsContext.drawImage(imageToPrint, 0, 0, null);
            printGraphicsContext.dispose();
            return Printable.PAGE_EXISTS;
        });

        if (printJob.printDialog()) {
            try {
                printJob.print();
            } catch (PrinterException printException) {
                JOptionPane.showMessageDialog(parentComponent, "Print failed: " + printException.getMessage(),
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