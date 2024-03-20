package com.biit.server.utils.pdf.events;

import com.biit.server.utils.exceptions.InvalidPdfException;
import com.lowagie.text.BadElementException;
import com.lowagie.text.Document;
import com.lowagie.text.Image;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPTableEvent;

import java.io.IOException;
import java.io.InputStream;

public class TableBackgroundEvent implements PdfPTableEvent {

    private final String imageResource;
    private static Image defaultBackgroundImage;
    private Image backgroundImage;
    private Document document;

    public TableBackgroundEvent(String imageResource) {
        super();
        this.imageResource = imageResource;
    }

    public TableBackgroundEvent(Image backgroundImage, Document document) {
        this(null);
        this.backgroundImage = backgroundImage;
        this.document = document;
    }

    private Image getBackgroundImage() {
        if (backgroundImage == null) {
            if (defaultBackgroundImage == null) {
                if (imageResource != null) {
                    try (InputStream inputStream = TableBackgroundEvent.class.getResourceAsStream(imageResource)) {
                        if (inputStream != null) {
                            defaultBackgroundImage = Image.getInstance(inputStream.readAllBytes());
                            defaultBackgroundImage.setAlignment(Image.UNDERLYING);
                            defaultBackgroundImage.scaleToFit(document.getPageSize().getWidth(), document.getPageSize().getHeight());
                            defaultBackgroundImage.setAbsolutePosition(0, 0);
                        }
                    } catch (NullPointerException | BadElementException | IOException ex) {
                        throw new InvalidPdfException(this.getClass(), ex);
                    }
                }
            }
            backgroundImage = defaultBackgroundImage;
        }
        return backgroundImage;
    }

    @Override
    public void tableLayout(PdfPTable ppt, float[][] widths, float[] heights, int headerRows, int rowStart,
                            PdfContentByte[] pcbs) {
        try {
            if (getBackgroundImage() != null) {
                final int columns = widths[0].length - 1;
                final Rectangle rect = new Rectangle(widths[0][0], heights[0], widths[0][columns], heights[1]);
                pcbs[PdfPTable.BASECANVAS].addImage(getBackgroundImage(), rect.getWidth(), 0, 0, -rect.getHeight(),
                        rect.getLeft(), rect.getTop());
            }
        } catch (Exception e) {
            throw new InvalidPdfException(this.getClass(), e);
        }
    }
}
