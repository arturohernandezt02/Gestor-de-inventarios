package u4.tapproyecto2026.service;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import u4.tapproyecto2026.model.Producto;
import u4.tapproyecto2026.model.VentaTabla;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PdfService {

    private static final DateTimeFormatter FILE_DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
    private static final DateTimeFormatter DISPLAY_DATETIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public String generarReporteProductos(List<Producto> productos) throws IOException {
        String destino = generarNombreArchivo("Reporte_Productos");

        try (PdfWriter writer = new PdfWriter(destino);
             PdfDocument pdf = new PdfDocument(writer);
             Document doc = new Document(pdf)) {

            doc.add(new Paragraph("Reporte de Inventario")
                    .setBold().setFontSize(18));

            doc.add(new Paragraph("Fecha: " + LocalDate.now()));
            doc.add(new Paragraph("\n"));

            Table tabla = new Table(UnitValue.createPercentArray(new float[]{10, 30, 25, 15, 20}))
                    .useAllAvailableWidth();

            tabla.addHeaderCell("ID");
            tabla.addHeaderCell("Nombre");
            tabla.addHeaderCell("Categoría");
            tabla.addHeaderCell("Precio");
            tabla.addHeaderCell("Stock");

            for (Producto p : productos) {
                tabla.addCell(String.valueOf(p.getId()));
                tabla.addCell(safeText(p.getNombre()));
                tabla.addCell(safeText(p.getCategoria()));
                tabla.addCell("$" + p.getPrecio());
                tabla.addCell(String.valueOf(p.getStock()));
            }

            doc.add(tabla);
        }

        return destino;
    }

    public String generarReporteVentas(List<VentaTabla> ventas) throws IOException {
        String destino = generarNombreArchivo("Reporte_Ventas");

        try (PdfWriter writer = new PdfWriter(destino);
             PdfDocument pdf = new PdfDocument(writer);
             Document doc = new Document(pdf)) {

            doc.add(new Paragraph("Reporte de Ventas")
                    .setBold().setFontSize(18)
                    .setTextAlignment(TextAlignment.CENTER));

            doc.add(new Paragraph("Fecha: " + LocalDateTime.now().format(DISPLAY_DATETIME_FORMAT)));
            doc.add(new Paragraph("\n"));

            Table tabla = new Table(UnitValue.createPercentArray(new float[]{10, 28, 12, 15, 15, 20}))
                    .useAllAvailableWidth();

            tabla.addHeaderCell("ID");
            tabla.addHeaderCell("Producto");
            tabla.addHeaderCell("Cantidad");
            tabla.addHeaderCell("Precio");
            tabla.addHeaderCell("Subtotal");
            tabla.addHeaderCell("Fecha");

            double total = 0;

            for (VentaTabla v : ventas) {
                tabla.addCell(String.valueOf(v.getIdVenta()));
                tabla.addCell(safeText(v.getNombreProducto()));
                tabla.addCell(String.valueOf(v.getCantidad()));
                tabla.addCell("$" + v.getPrecioUnitario());
                tabla.addCell("$" + v.getSubtotal());
                tabla.addCell(safeText(v.getFecha()));

                total += v.getSubtotal();
            }

            doc.add(tabla);

            doc.add(new Paragraph("\nTOTAL: $" + total)
                    .setBold()
                    .setTextAlignment(TextAlignment.RIGHT));
        }

        return destino;
    }

    private String safeText(String value) {
        return value != null ? value : "";
    }

    private String generarNombreArchivo(String prefijo) {
        return prefijo + "_" + LocalDateTime.now().format(FILE_DATE_FORMAT) + ".pdf";
    }
}
