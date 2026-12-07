package com.example.tecshop.controller;

import com.example.tecshop.service.ProductoService;
import java.math.BigDecimal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/consultas")
public class ConsultaController {

    private final ProductoService productoService;

    public ConsultaController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping("/listado")
    public String listado(Model model) {
        model.addAttribute("productos", productoService.getProductos(false));
        return "consultas/listado";
    }

    @PostMapping("/consultaDerivada")
    public String consultaDerivada(
            @RequestParam("precioInf") BigDecimal precioInf,
            @RequestParam("precioSup") BigDecimal precioSup,
            Model model) {
        model.addAttribute("productos",
                productoService.consultaDerivada(precioInf, precioSup));
        model.addAttribute("precioInf", precioInf);
        model.addAttribute("precioSup", precioSup);
        return "consultas/listado";
    }
}