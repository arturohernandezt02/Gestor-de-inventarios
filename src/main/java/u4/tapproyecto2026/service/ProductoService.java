package u4.tapproyecto2026.service;

import u4.tapproyecto2026.dao.ProductoDAO;
import u4.tapproyecto2026.model.Producto;

import java.sql.SQLException;
import java.util.List;

public class ProductoService {

    private final ProductoDAO dao = new ProductoDAO();

    public List<Producto> listar() throws SQLException {
        return dao.obtenerTodos();
    }

    public void insertar(String nombre, String categoria, double precio, int stock) throws SQLException {
        validarProducto(nombre, categoria, precio, stock);
        dao.insertar(new Producto(0, nombre.trim(), categoria.trim(), precio, stock));
    }

    public void actualizar(int id, String nombre, String categoria, double precio, int stock) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("Selecciona un producto válido para modificar.");
        }
        validarProducto(nombre, categoria, precio, stock);
        dao.actualizar(new Producto(id, nombre.trim(), categoria.trim(), precio, stock));
    }

    public void eliminar(int id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("Selecciona un producto válido para eliminar.");
        }
        dao.eliminar(id);
    }

    private void validarProducto(String nombre, String categoria, double precio, int stock) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del producto no puede estar vacío.");
        }
        if (categoria == null || categoria.isBlank()) {
            throw new IllegalArgumentException("Debes seleccionar una categoría.");
        }
        if (!Double.isFinite(precio) || precio < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo.");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo.");
        }
    }
}
