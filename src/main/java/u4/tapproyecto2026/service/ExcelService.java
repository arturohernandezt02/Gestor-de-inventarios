package u4.tapproyecto2026.service;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import u4.tapproyecto2026.model.Producto;
import u4.tapproyecto2026.model.VentaTabla;

import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ExcelService {

    private static final DateTimeFormatter FILE_DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    public String exportarProductos(List<Producto> productos) throws IOException {
        String archivo = generarNombreArchivo("Reporte_Productos");

        try (Workbook workbook = new XSSFWorkbook();
             FileOutputStream fos = new FileOutputStream(archivo)) {

            Sheet sheet = workbook.createSheet("Inventario");

            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("ID");
            header.createCell(1).setCellValue("Nombre");
            header.createCell(2).setCellValue("Categoría");
            header.createCell(3).setCellValue("Precio");
            header.createCell(4).setCellValue("Stock");

            int fila = 1;
            for (Producto p : productos) {
                Row row = sheet.createRow(fila++);

                row.createCell(0).setCellValue(p.getId());
                row.createCell(1).setCellValue(p.getNombre() != null ? p.getNombre() : "");
                row.createCell(2).setCellValue(p.getCategoria() != null ? p.getCategoria() : "");
                row.createCell(3).setCellValue(p.getPrecio());
                row.createCell(4).setCellValue(p.getStock());
            }

            for (int i = 0; i < 5; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(fos);
        }

        return archivo;
    }

    public String exportarVentas(List<VentaTabla> ventas) throws IOException {
        String archivo = generarNombreArchivo("Reporte_Ventas");

        try (Workbook workbook = new XSSFWorkbook();
             FileOutputStream fos = new FileOutputStream(archivo)) {

            Sheet sheet = workbook.createSheet("Ventas");

            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("ID Venta");
            header.createCell(1).setCellValue("Producto");
            header.createCell(2).setCellValue("Cantidad");
            header.createCell(3).setCellValue("Precio");
            header.createCell(4).setCellValue("Subtotal");
            header.createCell(5).setCellValue("Fecha");

            int fila = 1;
            for (VentaTabla v : ventas) {
                Row row = sheet.createRow(fila++);

                row.createCell(0).setCellValue(v.getIdVenta());
                row.createCell(1).setCellValue(v.getNombreProducto() != null ? v.getNombreProducto() : "");
                row.createCell(2).setCellValue(v.getCantidad());
                row.createCell(3).setCellValue(v.getPrecioUnitario());
                row.createCell(4).setCellValue(v.getSubtotal());
                row.createCell(5).setCellValue(v.getFecha() != null ? v.getFecha() : "");
            }

            for (int i = 0; i < 6; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(fos);
        }

        return archivo;
    }

    private String generarNombreArchivo(String prefijo) {
        return prefijo + "_" + LocalDateTime.now().format(FILE_DATE_FORMAT) + ".xlsx";
    }
}
