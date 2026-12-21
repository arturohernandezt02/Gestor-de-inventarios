package u4.tapproyecto2026.service;

import u4.tapproyecto2026.dao.VentaDAO;
import u4.tapproyecto2026.model.VentaTabla;
import u4.tapproyecto2026.util.Conexion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VentaService {

    private final VentaDAO ventaDAO = new VentaDAO();

    public List<VentaTabla> listarVentas() throws SQLException {
        return ventaDAO.obtenerVentas();
    }

    public void registrarVenta(int idProducto, int cantidad, double precio) throws SQLException {
        if (idProducto <= 0) {
            throw new IllegalArgumentException("Selecciona un producto válido.");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
        }
        if (!Double.isFinite(precio) || precio < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo.");
        }

        try (Connection con = Conexion.getConnection()) {
            con.setAutoCommit(false);

            try {
                // 1. Descontar stock de forma atómica verificando disponibilidad
                String sqlStock = "UPDATE productos SET stock = stock - ? WHERE id_productos = ? AND stock >= ?";
                try (PreparedStatement psStock = con.prepareStatement(sqlStock)) {
                    psStock.setInt(1, cantidad);
                    psStock.setInt(2, idProducto);
                    psStock.setInt(3, cantidad);
                    int updated = psStock.executeUpdate();
                    if (updated == 0) {
                        throw new SQLException("Stock insuficiente para realizar la venta.");
                    }
                }

                double total = cantidad * precio;

                // 2. Insertar cabecera de venta
                int idVenta;
                String sqlVenta = "INSERT INTO ventas (total, fecha) VALUES (?, NOW())";
                try (PreparedStatement psVenta = con.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS)) {
                    psVenta.setDouble(1, total);
                    psVenta.executeUpdate();

                    try (ResultSet rs = psVenta.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException("No se pudo obtener el ID de la venta generada.");
                        }
                        idVenta = rs.getInt(1);
                    }
                }

                // 3. Insertar detalle guardando el precio unitario histórico
                String sqlDetalle = "INSERT INTO detalle_ventas (id_venta, id_producto, cantidad, precio_unitario, subtotal) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement psDetalle = con.prepareStatement(sqlDetalle)) {
                    psDetalle.setInt(1, idVenta);
                    psDetalle.setInt(2, idProducto);
                    psDetalle.setInt(3, cantidad);
                    psDetalle.setDouble(4, precio);
                    psDetalle.setDouble(5, total);
                    psDetalle.executeUpdate();
                }

                con.commit();

            } catch (Exception e) {
                con.rollback();
                if (e instanceof SQLException sqlEx) {
                    throw sqlEx;
                }
                throw new SQLException("Error al registrar la venta.", e);
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public void eliminarVenta(int idVenta) throws SQLException {
        if (idVenta <= 0) {
            throw new IllegalArgumentException("Selecciona una venta válida para eliminar.");
        }

        try (Connection con = Conexion.getConnection()) {
            con.setAutoCommit(false);

            try {
                // 1. Obtener los productos y cantidades vendidos para restaurar el stock
                List<int[]> detalles = new ArrayList<>();
                String sqlObtenerDetalle = "SELECT id_producto, cantidad FROM detalle_ventas WHERE id_venta = ?";
                try (PreparedStatement psSelect = con.prepareStatement(sqlObtenerDetalle)) {
                    psSelect.setInt(1, idVenta);
                    try (ResultSet rs = psSelect.executeQuery()) {
                        while (rs.next()) {
                            detalles.add(new int[]{rs.getInt("id_producto"), rs.getInt("cantidad")});
                        }
                    }
                }

                // 2. Restaurar stock de cada producto de la venta
                String sqlRestaurarStock = "UPDATE productos SET stock = stock + ? WHERE id_productos = ?";
                try (PreparedStatement psStock = con.prepareStatement(sqlRestaurarStock)) {
                    for (int[] detalle : detalles) {
                        psStock.setInt(1, detalle[1]);
                        psStock.setInt(2, detalle[0]);
                        psStock.executeUpdate();
                    }
                }

                // 3. Eliminar detalle
                String sqlDetalle = "DELETE FROM detalle_ventas WHERE id_venta = ?";
                try (PreparedStatement ps1 = con.prepareStatement(sqlDetalle)) {
                    ps1.setInt(1, idVenta);
                    ps1.executeUpdate();
                }

                // 4. Eliminar venta
                String sqlVenta = "DELETE FROM ventas WHERE id_venta = ?";
                try (PreparedStatement ps2 = con.prepareStatement(sqlVenta)) {
                    ps2.setInt(1, idVenta);
                    ps2.executeUpdate();
                }

                con.commit();

            } catch (Exception e) {
                con.rollback();
                if (e instanceof SQLException sqlEx) {
                    throw sqlEx;
                }
                throw new SQLException("Error al eliminar la venta.", e);
            } finally {
                con.setAutoCommit(true);
            }
        }
    }
}
