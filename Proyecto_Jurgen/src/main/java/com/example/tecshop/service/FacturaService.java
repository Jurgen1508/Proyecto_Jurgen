package com.example.tecshop.service;

import com.example.tecshop.domain.EstadoFactura;
import com.example.tecshop.domain.Factura;
import com.example.tecshop.domain.Item;
import com.example.tecshop.domain.Venta;
import com.example.tecshop.repository.FacturaRepository;
import com.example.tecshop.repository.ProductoRepository;
import com.example.tecshop.repository.UsuarioRepository;
import com.example.tecshop.repository.VentaRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FacturaService {

    private final FacturaRepository facturaRepository;
    private final VentaRepository ventaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public FacturaService(FacturaRepository facturaRepository,
            VentaRepository ventaRepository,
            ProductoRepository productoRepository,
            UsuarioRepository usuarioRepository) {
        this.facturaRepository = facturaRepository;
        this.ventaRepository = ventaRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public Integer confirmarCompra(String username, List<Item> carrito) {
        if (carrito.isEmpty()) {
            throw new IllegalArgumentException("El carrito está vacío.");
        }

        var usuario = usuarioRepository.findByUsernameAndActivoTrue(username)
                .orElseThrow(() -> new IllegalArgumentException(
                        "La cuenta no está disponible."));

        var factura = new Factura();
        factura.setUsuario(usuario);
        factura.setFecha(LocalDateTime.now());
        factura.setEstado(EstadoFactura.Activa);

        var itemsOrdenados = carrito.stream()
                .sorted(Comparator.comparing(item -> item.getProducto().getIdProducto()))
                .toList();

        List<Venta> ventas = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (Item item : itemsOrdenados) {
            Integer idProducto = item.getProducto().getIdProducto();
            var producto = productoRepository.findLockedByIdProducto(idProducto)
                    .filter(p -> p.isActivo())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Uno de los productos ya no está disponible."));

            int cantidad = item.getCantidad();

            if (cantidad < 1 || producto.getExistencias() == null
                    || cantidad > producto.getExistencias()) {
                throw new IllegalArgumentException(
                        "No hay existencias suficientes de "
                        + producto.getDescripcion() + ".");
            }

            BigDecimal precio = producto.getPrecio();
            if (precio == null || precio.signum() <= 0) {
                throw new IllegalArgumentException(
                        "El precio de " + producto.getDescripcion() + " no es válido.");
            }

            var venta = new Venta();
            venta.setFactura(factura);
            venta.setProducto(producto);
            venta.setCantidad(cantidad);
            venta.setPrecioHistorico(precio);
            ventas.add(venta);

            total = total.add(precio.multiply(BigDecimal.valueOf(cantidad)));
            producto.setExistencias(producto.getExistencias() - cantidad);
        }

        factura.setTotal(total);
        facturaRepository.save(factura);
        ventaRepository.saveAll(ventas);

        return factura.getIdFactura();
    }

    @Transactional(readOnly = true)
    public Optional<Factura> getFactura(Integer idFactura, String username) {
        return facturaRepository.findByIdFacturaConDetalle(idFactura, username);
    }
}