package com.biit.server.utils.pdf;

/*-
 * #%L
 * Rest Server Utils
 * %%
 * Copyright (C) 2021 - 2025 BiiT Sourcing Solutions S.L.
 * %%
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 * #L%
 */

import com.biit.server.utils.exceptions.EmptyPdfBodyException;
import com.biit.server.utils.exceptions.InvalidPdfException;
import com.biit.server.utils.exceptions.InvalidXmlElementException;
import com.biit.server.utils.pdf.events.FooterEvent;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfWriter;

import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;

public abstract class PdfDocument {
    public static final int DEFAULT_RIGHT_MARGIN = 30;
    public static final int DEFAULT_LEFT_MARGIN = 30;
    public static final int DEFAULT_TOP_MARGIN = 30;
    public static final int DEFAULT_BOTTOM_MARGIN = 30;

    private String metadataDocumentName = "PDF Document";
    private String metadataDocumentSubject = "PDF Document";
    private String metadataDocumentAuthor = "BiiT Sourcing Solutions S.L.";
    private String metadataDocumentCreator = "BiiT Sourcing Solutions S.L.";

    private int rightMargin = DEFAULT_RIGHT_MARGIN;
    private int leftMargin = DEFAULT_LEFT_MARGIN;
    private int topMargin = DEFAULT_TOP_MARGIN;
    private int bottomMargin = DEFAULT_BOTTOM_MARGIN;

    static {
        FontFactory.defaultEmbedding = true;
    }

    protected Document addMetaData(Document document) {
        document.addTitle(metadataDocumentName);
        document.addAuthor(metadataDocumentAuthor);
        document.addCreator(metadataDocumentCreator);
        document.addSubject(metadataDocumentSubject);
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
        final Document document = new Document(getPageSize(), rightMargin, leftMargin, topMargin, bottomMargin);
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
        try (Document document = new Document(getPageSize(), rightMargin, leftMargin, topMargin, bottomMargin)) {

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


    public String getMetadataDocumentName() {
        return metadataDocumentName;
    }

    public void setMetadataDocumentName(String metadataDocumentName) {
        this.metadataDocumentName = metadataDocumentName;
    }

    public String getMetadataDocumentSubject() {
        return metadataDocumentSubject;
    }

    public void setMetadataDocumentSubject(String metadataDocumentSubject) {
        this.metadataDocumentSubject = metadataDocumentSubject;
    }

    public String getMetadataDocumentAuthor() {
        return metadataDocumentAuthor;
    }

    public void setMetadataDocumentAuthor(String metadataDocumentAuthor) {
        this.metadataDocumentAuthor = metadataDocumentAuthor;
    }

    public String getMetadataDocumentCreator() {
        return metadataDocumentCreator;
    }

    public void setMetadataDocumentCreator(String metadataDocumentCreator) {
        this.metadataDocumentCreator = metadataDocumentCreator;
    }

    public int getRightMargin() {
        return rightMargin;
    }

    public void setRightMargin(int rightMargin) {
        this.rightMargin = rightMargin;
    }

    public int getLeftMargin() {
        return leftMargin;
    }

    public void setLeftMargin(int leftMargin) {
        this.leftMargin = leftMargin;
    }

    public int getTopMargin() {
        return topMargin;
    }

    public void setTopMargin(int topMargin) {
        this.topMargin = topMargin;
    }

    public int getBottomMargin() {
        return bottomMargin;
    }

    public void setBottomMargin(int bottomMargin) {
        this.bottomMargin = bottomMargin;
    }
}
