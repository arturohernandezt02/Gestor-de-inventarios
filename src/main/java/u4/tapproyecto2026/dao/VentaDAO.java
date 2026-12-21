package u4.tapproyecto2026.dao;

import u4.tapproyecto2026.model.VentaTabla;
import u4.tapproyecto2026.util.Conexion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VentaDAO {

    public List<VentaTabla> obtenerVentas() throws SQLException {
        List<VentaTabla> lista = new ArrayList<>();

        String sql = "SELECT dv.id_venta, p.nombre, dv.cantidad, dv.precio_unitario, dv.subtotal, v.fecha " +
                "FROM detalle_ventas dv " +
                "JOIN productos p ON dv.id_producto = p.id_productos " +
                "JOIN ventas v ON dv.id_venta = v.id_venta " +
                "ORDER BY v.fecha DESC";

        try (Connection con = Conexion.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                lista.add(new VentaTabla(
                        rs.getInt("id_venta"),
                        rs.getString("nombre"),
                        rs.getInt("cantidad"),
                        rs.getDouble("precio_unitario"),
                        rs.getDouble("subtotal"),
                        rs.getString("fecha")
                ));
            }
        }

        return lista;
    }
}
