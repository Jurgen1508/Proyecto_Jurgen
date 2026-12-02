package com.example.tecshop.controller;

import com.example.tecshop.service.CategoriaService;
import com.example.tecshop.service.ProductoService;
import java.util.Collections;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class IndexController {

    private final ProductoService productoService;
    private final CategoriaService categoriaService;

    public IndexController(ProductoService productoService,
            CategoriaService categoriaService) {
        this.productoService = productoService;
        this.categoriaService = categoriaService;
    }

    @GetMapping("/")
    public String cargarPaginaInicio(Model model) {
        model.addAttribute("productos", productoService.getProductos(true));
        model.addAttribute("categorias", categoriaService.getCategorias(true));
        return "index";
    }

    @GetMapping("/consultas/{idCategoria}")
    public String listado(@PathVariable("idCategoria") Integer idCategoria, Model model) {
        model.addAttribute("idCategoriaActual", idCategoria);

        var categoria = categoriaService.getCategoria(idCategoria);
        if (categoria.isEmpty()) {
            model.addAttribute("productos", Collections.emptyList());
        } else {
            model.addAttribute("productos", categoria.get().getProductos());
        }

        model.addAttribute("categorias", categoriaService.getCategorias(true));
        return "index";
    }
}