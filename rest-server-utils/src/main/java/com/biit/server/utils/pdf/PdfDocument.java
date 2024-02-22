package com.biit.server.utils.pdf;

import com.biit.server.utils.exceptions.EmptyPdfBodyException;
import com.biit.server.utils.exceptions.InvalidPdfException;
import com.biit.server.utils.exceptions.InvalidXmlElementException;
import com.biit.server.utils.pdf.events.FooterEvent;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfWriter;

import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;

public abstract class PdfDocument {
    private static final String DEFAULT_DOCUMENT_NAME = "PDF Document";
    private static final String DEFAULT_DOCUMENT_SUBJECT = "PDF Document";
    private static final String DOCUMENT_AUTHOR = "BiiT Sourcing Solutions S.L.";
    private static final String DOCUMENT_CREATOR = "BiiT Sourcing Solutions S.L.";

    private static final int RIGHT_MARGIN = 30;
    private static final int LEFT_MARGIN = 30;
    private static final int TOP_MARGIN = 30;
    private static final int BOTTOM_MARGIN = 30;


    private PdfWriter writer;

    protected Document addMetaData(Document document) {
        document.addTitle(DEFAULT_DOCUMENT_NAME);
        document.addAuthor(DOCUMENT_AUTHOR);
        document.addCreator(DOCUMENT_CREATOR);
        document.addSubject(DEFAULT_DOCUMENT_SUBJECT);
        document.addCreationDate();
        return document;
    }

    private void generatePDF(Document document, PdfWriter writer) throws EmptyPdfBodyException, InvalidXmlElementException, DocumentException {
        addMetaData(document);
        document.open();
        createContent(document, writer);
        document.close();
    }

    protected abstract void createContent(Document document, PdfWriter writer) throws InvalidXmlElementException, DocumentException, EmptyPdfBodyException;

    protected void addEvent(PdfWriter writer) {
        writer.setPageEvent(new FooterEvent());
    }

    /**
     * Pdf as byte array. Be careful with big PDF files.
     *
     * @return
     * @throws EmptyPdfBodyException
     * @throws DocumentException
     * @throws InvalidXmlElementException
     */
    public final byte[] generate() throws EmptyPdfBodyException, DocumentException, InvalidXmlElementException {
        final Document document = new Document(getPageSize(), RIGHT_MARGIN, LEFT_MARGIN, TOP_MARGIN, BOTTOM_MARGIN);
        final ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        final PdfWriter writer = PdfWriter.getInstance(document, byteArrayOutputStream);
        addEvent(writer);
        generatePDF(document, writer);
        return byteArrayOutputStream.toByteArray();

    }

    protected abstract void addDocumentWriterEvents(PdfWriter writer);

    public int createFile(String path) {
        if (!path.endsWith(".pdf")) {
            path += ".pdf";
        }

        // DIN A6 105 x 148 mm
        try (Document document = new Document(getPageSize(), RIGHT_MARGIN, LEFT_MARGIN, TOP_MARGIN, BOTTOM_MARGIN)) {

            try {
                final PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(path));
                addEvent(writer);
                generatePDF(document, writer);
                return writer.getPageNumber();
            } catch (Exception e) {
                throw new InvalidPdfException(this.getClass(), e);
            }
        }
    }

    protected abstract Rectangle getPageSize();

    public PdfPCell getEmptyCell() {
        return getEmptyCell(1);
    }

    protected PdfPCell getEmptyCell(int colspan) {
        final Paragraph p = new Paragraph(" ", new Font(PdfTheme.getBasicFont(), PdfTheme.FONT_SIZE));
        final PdfPCell cell = new PdfPCell(p);
        cell.setColspan(colspan);
        cell.setBorder(0);
        return cell;
    }

}
