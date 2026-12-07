package com.example.tecshop.service;

import com.example.tecshop.domain.Item;
import com.example.tecshop.domain.Producto;
import com.example.tecshop.repository.ProductoRepository;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CarritoService {

    private static final String ATRIBUTO_CARRITO = "carrito";

    private final ProductoRepository productoRepository;

    public CarritoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    @SuppressWarnings("unchecked")
    public List<Item> obtenerCarrito(HttpSession session) {
        var carrito = (List<Item>) session.getAttribute(ATRIBUTO_CARRITO);

        if (carrito == null) {
            carrito = new ArrayList<>();
            session.setAttribute(ATRIBUTO_CARRITO, carrito);
        }

        return carrito;
    }

    public void agregar(HttpSession session, Integer idProducto) {
        var producto = obtenerProductoActivo(idProducto);
        var carrito = obtenerCarrito(session);

        for (Item item : carrito) {
            if (item.getProducto().getIdProducto().equals(idProducto)) {
                long cantidad = (long) item.getCantidad() + 1;
                validarCantidad(producto, cantidad);
                item.setCantidad((int) cantidad);
                item.setProducto(producto);
                return;
            }
        }

        validarCantidad(producto, 1);
        carrito.add(new Item(producto, 1, producto.getPrecio()));
    }

    public void actualizar(HttpSession session, Integer idProducto, int cantidad) {
        var carrito = obtenerCarrito(session);
        var item = carrito.stream()
                .filter(articulo -> articulo.getProducto().getIdProducto().equals(idProducto))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "El producto no está en el carrito."));

        var producto = obtenerProductoActivo(idProducto);
        validarCantidad(producto, cantidad);
        item.setCantidad(cantidad);
        item.setProducto(producto);
    }

    public void eliminar(HttpSession session, Integer idProducto) {
        obtenerCarrito(session).removeIf(
                item -> item.getProducto().getIdProducto().equals(idProducto));
    }

    public BigDecimal calcularTotal(HttpSession session) {
        return obtenerCarrito(session).stream()
                .map(Item::getSubTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void vaciar(HttpSession session) {
        session.removeAttribute(ATRIBUTO_CARRITO);
    }

    private Producto obtenerProductoActivo(Integer idProducto) {
        return productoRepository.findById(idProducto)
                .filter(Producto::isActivo)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El producto no está disponible."));
    }

    private void validarCantidad(Producto producto, long cantidad) {
        if (cantidad < 1) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }

        if (producto.getExistencias() == null || cantidad > producto.getExistencias()) {
            throw new IllegalArgumentException(
                    "No hay existencias suficientes de " + producto.getDescripcion() + ".");
        }
    }
}