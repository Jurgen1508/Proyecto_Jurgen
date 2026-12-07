package com.example.tecshop.controller;

import com.example.tecshop.domain.Item;
import com.example.tecshop.service.CarritoService;
import com.example.tecshop.service.FacturaService;
import jakarta.servlet.http.HttpSession;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.WebUtils;

@Controller
public class CarritoController {

    private final CarritoService carritoService;
    private final FacturaService facturaService;

    public CarritoController(CarritoService carritoService, FacturaService facturaService) {
        this.carritoService = carritoService;
        this.facturaService = facturaService;
    }

    @GetMapping("/carrito/listado")
    public String listado(HttpSession session, Model model) {
        synchronized (WebUtils.getSessionMutex(session)) {
            var items = carritoService.obtenerCarrito(session).stream()
                    .map(item -> new Item(item.getProducto(), item.getCantidad(),
                            item.getPrecioHistorico()))
                    .toList();

            model.addAttribute("items", items);
            model.addAttribute("total", carritoService.calcularTotal(session));
        }

        return "carrito/listado";
    }

    @PostMapping("/carrito/agregar")
    public String agregar(@RequestParam("idProducto") Integer idProducto,
            HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            synchronized (WebUtils.getSessionMutex(session)) {
                carritoService.agregar(session, idProducto);
            }
            redirectAttributes.addFlashAttribute("todoOk", "Producto agregado al carrito.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/carrito/listado";
    }

    @PostMapping("/carrito/actualizar")
    public String actualizar(@RequestParam("idProducto") Integer idProducto,
            @RequestParam("cantidad") int cantidad,
            HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            synchronized (WebUtils.getSessionMutex(session)) {
                carritoService.actualizar(session, idProducto, cantidad);
            }
            redirectAttributes.addFlashAttribute("todoOk", "Cantidad actualizada.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/carrito/listado";
    }

    @PostMapping("/carrito/eliminar")
    public String eliminar(@RequestParam("idProducto") Integer idProducto,
            HttpSession session, RedirectAttributes redirectAttributes) {
        synchronized (WebUtils.getSessionMutex(session)) {
            carritoService.eliminar(session, idProducto);
        }

        redirectAttributes.addFlashAttribute("todoOk", "Producto quitado del carrito.");
        return "redirect:/carrito/listado";
    }

    @PostMapping("/facturar/carrito")
    public String confirmar(HttpSession session, Principal principal,
            RedirectAttributes redirectAttributes) {
        if (principal == null) {
            return "redirect:/login";
        }

        try {
            synchronized (WebUtils.getSessionMutex(session)) {
                Integer idFactura = facturaService.confirmarCompra(
                        principal.getName(), carritoService.obtenerCarrito(session));
                carritoService.vaciar(session);
                redirectAttributes.addAttribute("idFactura", idFactura);
            }

            return "redirect:/facturar/carrito";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/carrito/listado";
        }
    }

    @GetMapping("/facturar/carrito")
    public String verFactura(@RequestParam("idFactura") Integer idFactura,
            Principal principal, Model model) {
        if (principal == null) {
            return "redirect:/login";
        }

        var factura = facturaService.getFactura(idFactura, principal.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        model.addAttribute("factura", factura);
        return "carrito/verFactura";
    }
}