package com.example.tecshop.controller;

import com.example.tecshop.domain.Categoria;
import com.example.tecshop.service.CategoriaService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categoria")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping("/listado")
    public String listado(Model model) {
        var categorias = categoriaService.getCategorias(false);
        model.addAttribute("categorias", categorias);
        model.addAttribute("totalCategorias", categorias.size());
        model.addAttribute("categoria", new Categoria());
        return "categoria/listado";
    }

    @PostMapping("/guardar")
    public String guardar(Categoria categoria, RedirectAttributes redirectAttributes) {
        try {
            categoriaService.save(categoria);
            redirectAttributes.addFlashAttribute("todoOk", "Categoría guardada.");
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error", "No se pudo guardar la categoría.");
        }
        return "redirect:/categoria/listado";
    }

    @GetMapping("/modificar/{idCategoria}")
    public String modificar(@PathVariable("idCategoria") Integer idCategoria,
            Model model, RedirectAttributes redirectAttributes) {
        var categoria = categoriaService.getCategoria(idCategoria);
        if (categoria.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "La categoría no existe.");
            return "redirect:/categoria/listado";
        }

        model.addAttribute("categoria", categoria.get());
        return "categoria/modifica";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam("idCategoria") Integer idCategoria,
            RedirectAttributes redirectAttributes) {
        try {
            categoriaService.delete(idCategoria);
            redirectAttributes.addFlashAttribute("todoOk", "Categoría eliminada.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error",
                    "No se puede eliminar la categoría. Tiene datos asociados.");
        }
        return "redirect:/categoria/listado";
    }
}