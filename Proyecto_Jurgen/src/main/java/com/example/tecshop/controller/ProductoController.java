package com.example.tecshop.controller;

import com.example.tecshop.domain.Producto;
import com.example.tecshop.service.CategoriaService;
import com.example.tecshop.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/producto")
public class ProductoController {

    private final ProductoService productoService;
    private final CategoriaService categoriaService;

    public ProductoController(ProductoService productoService,
            CategoriaService categoriaService) {
        this.productoService = productoService;
        this.categoriaService = categoriaService;
    }

    @GetMapping("/listado")
    public String listado(Model model) {
        var productos = productoService.getProductos(false);
        model.addAttribute("productos", productos);
        model.addAttribute("totalProductos", productos.size());
        model.addAttribute("producto", new Producto());
        model.addAttribute("categorias", categoriaService.getCategorias(false));
        return "producto/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Producto producto, BindingResult resultado,
            RedirectAttributes redirectAttributes) {
       if (resultado.hasErrors()
        || producto.getCategoria() == null
        || producto.getCategoria().getIdCategoria() == null) {
            redirectAttributes.addFlashAttribute("error",
                    "Revisá la descripción, el precio, las existencias y la categoría.");
            return "redirect:/producto/listado";
        }

        try {
            productoService.save(producto);
            redirectAttributes.addFlashAttribute("todoOk", "Producto guardado.");
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error", "No se pudo guardar el producto.");
        }
        return "redirect:/producto/listado";
    }

    @GetMapping("/modificar/{idProducto}")
    public String modificar(@PathVariable("idProducto") Integer idProducto,
            Model model, RedirectAttributes redirectAttributes) {
        var producto = productoService.getProducto(idProducto);
        if (producto.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "El producto no existe.");
            return "redirect:/producto/listado";
        }

        model.addAttribute("producto", producto.get());
        model.addAttribute("categorias", categoriaService.getCategorias(false));
        return "producto/modifica";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam("idProducto") Integer idProducto,
            RedirectAttributes redirectAttributes) {
        try {
            productoService.delete(idProducto);
            redirectAttributes.addFlashAttribute("todoOk", "Producto eliminado.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error",
                    "No se puede eliminar el producto. Tiene datos asociados.");
        }
        return "redirect:/producto/listado";
    }
}