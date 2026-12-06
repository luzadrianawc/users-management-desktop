package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.service.dto.report.ExportFormat;
import com.jcaa.usersmanagement.application.service.dto.report.ReportTable;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Exporta a PDF con OpenPDF: título, fecha, cantidad de registros y una tabla simple. */
public final class PdfReportExportStrategy implements ReportExportStrategy {

  private static final DateTimeFormatter DATE_FORMAT =
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
  private static final Color HEADER_BACKGROUND = new Color(220, 220, 220);

  @Override
  public ExportFormat format() {
    return ExportFormat.PDF;
  }

  @Override
  public void write(
      final ReportTable table, final LocalDateTime generatedAt, final OutputStream output)
      throws IOException {
    final Document document = new Document(PageSize.A4.rotate(), 36, 36, 36, 36);
    try {
      final PdfWriter writer = PdfWriter.getInstance(document, output);
      writer.setCloseStream(false);
      document.open();

      document.add(
          new Paragraph(table.queryName(), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14)));
      final Paragraph meta =
          new Paragraph(
              "Generado: "
                  + DATE_FORMAT.format(generatedAt)
                  + "   |   Registros: "
                  + table.rowCount(),
              FontFactory.getFont(FontFactory.HELVETICA, 9));
      meta.setSpacingAfter(10);
      document.add(meta);

      if (table.isEmpty()) {
        document.add(new Paragraph("No se encontraron registros."));
      } else {
        document.add(buildTable(table));
      }
    } catch (final DocumentException exception) {
      throw new IOException(exception.getMessage(), exception);
    } finally {
      if (document.isOpen()) {
        document.close();
      }
    }
  }

  private static PdfPTable buildTable(final ReportTable table) {
    final Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9);
    final Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 9);
    final PdfPTable pdfTable = new PdfPTable(table.headers().size());
    pdfTable.setWidthPercentage(100);
    pdfTable.setHeaderRows(1);

    for (final String header : table.headers()) {
      final PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
      cell.setBackgroundColor(HEADER_BACKGROUND);
      cell.setHorizontalAlignment(Element.ALIGN_CENTER);
      cell.setPadding(4);
      pdfTable.addCell(cell);
    }
    for (final List<String> row : table.rows()) {
      for (int i = 0; i < table.headers().size(); i++) {
        final String value = i < row.size() && row.get(i) != null ? row.get(i) : "";
        final PdfPCell cell = new PdfPCell(new Phrase(value, cellFont));
        cell.setPadding(3);
        pdfTable.addCell(cell);
      }
    }
    return pdfTable;
  }
}
