package com.biit.server.utils.pdf.events;


import com.biit.server.utils.pdf.PdfTheme;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfWriter;

public class FooterEvent extends PdfPageEventHelper {
    private static final int BOTTOM_MARGIN = 0;

    private static String footerText = "";

    /**
     * Adds a footer to every page
     */
    @Override
    public void onEndPage(PdfWriter writer, Document document) {
        //if (writer.getPageNumber() % 2 == 0) {
        final PdfContentByte cb = writer.getDirectContent();
        final Phrase footer = new Phrase(footerText,
                new Font(PdfTheme.getFooterFont(), PdfTheme.FOOTER_FONT_SIZE));
        ColumnText.showTextAligned(cb, Element.ALIGN_CENTER, footer, (document.right() - document.left()) / 2 + document.leftMargin(),
                document.bottom() + BOTTOM_MARGIN, 0);
        //}
    }

    public static void setFooterText(String footerText) {
        FooterEvent.footerText = footerText;
    }
}
