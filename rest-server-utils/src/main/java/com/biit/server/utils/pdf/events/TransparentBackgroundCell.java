package com.biit.server.utils.pdf.events;

import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfGState;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPCellEvent;
import com.lowagie.text.pdf.PdfPTable;

import java.awt.Color;

/**
 * Event for creating a transparent cell.
 */
public class TransparentBackgroundCell implements PdfPCellEvent {
    private static final float OPACITY = 0.6f;

    private final PdfGState documentGs = new PdfGState();

    public TransparentBackgroundCell() {
        documentGs.setFillOpacity(OPACITY);
        documentGs.setStrokeOpacity(1f);
    }

    @Override
    public void cellLayout(PdfPCell cell, Rectangle rect, PdfContentByte[] canvas) {
        final PdfContentByte cb = canvas[PdfPTable.BACKGROUNDCANVAS];
        cb.saveState();
        cb.setGState(documentGs);
        cb.setColorFill(Color.WHITE);
        cb.rectangle(rect.getLeft(), rect.getBottom(), rect.getWidth(), rect.getHeight());
        cb.fill();
        cb.restoreState();
    }
}
