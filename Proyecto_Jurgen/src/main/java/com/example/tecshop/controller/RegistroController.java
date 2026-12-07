package com.example.tecshop.controller;

import com.example.tecshop.domain.Usuario;
import com.example.tecshop.service.RegistroService;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/registro")
public class RegistroController {

    private final RegistroService registroService;

    public RegistroController(RegistroService registroService) {
        this.registroService = registroService;
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "registro/nuevo";
    }

    @PostMapping("/crearUsuario")
    public String crearUsuario(@Valid Usuario usuario, BindingResult resultado,
            Model model) {
        if (resultado.hasErrors()) {
            model.addAttribute("error", "Revisá los datos del formulario.");
            return "registro/nuevo";
        }

        try {
            registroService.crearUsuario(usuario);
            model.addAttribute("titulo", "Activación de cuenta");
            model.addAttribute("mensaje", "Revisá tu correo para activar la cuenta.");
            return "registro/salida";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        } catch (DataIntegrityViolationException e) {
            model.addAttribute("error", "No se pudo registrar el usuario o el correo.");
        } catch (MessagingException | MailException e) {
            model.addAttribute("error", "No se pudo enviar el correo de activación.");
        }

        return "registro/nuevo";
    }

    @GetMapping("/activacion/{username}/{clave}")
    public String mostrarActivacion(
            @PathVariable("username") String username,
            @PathVariable("clave") String clave,
            Model model) {
        model.addAttribute("username", username);
        model.addAttribute("claveTemporal", clave);
        return "registro/activa";
    }

    @PostMapping("/activar")
    public String activar(
            @RequestParam("username") String username,
            @RequestParam("claveTemporal") String claveTemporal,
            @RequestParam("nuevaClave") String nuevaClave,
            Model model) {
        try {
            registroService.activar(username, claveTemporal, nuevaClave);
            model.addAttribute("titulo", "Cuenta activada");
            model.addAttribute("mensaje", "Ya podés iniciar sesión con tu contraseña.");
            return "registro/salida";
        } catch (IllegalArgumentException e) {
            model.addAttribute("username", username);
            model.addAttribute("claveTemporal", claveTemporal);
            model.addAttribute("error", e.getMessage());
            return "registro/activa";
        }
    }
    @GetMapping("/recordar")
public String recordar() {
    return "registro/recordar";
}

@PostMapping("/recordarUsuario")
public String recordarUsuario(
        @RequestParam("username") String username,
        @RequestParam("correo") String correo,
        Model model) {
    try {
        registroService.solicitarRecuperacion(username, correo);
    } catch (MessagingException | MailException e) {
        model.addAttribute("error", "No se pudo enviar el correo. Intentá de nuevo.");
        return "registro/recordar";
    }

    model.addAttribute("titulo", "Recuperar contraseña");
    model.addAttribute("mensaje",
            "Si los datos coinciden con una cuenta activa, recibirás un enlace por correo.");
    return "registro/salida";
}

@GetMapping("/restablecer/{username}/{clave}")
public String mostrarRestablecimiento(
        @PathVariable("username") String username,
        @PathVariable("clave") String clave,
        Model model) {
    model.addAttribute("username", username);
    model.addAttribute("claveTemporal", clave);
    return "registro/restablecer";
}

@PostMapping("/restablecer")
public String restablecer(
        @RequestParam("username") String username,
        @RequestParam("claveTemporal") String claveTemporal,
        @RequestParam("nuevaClave") String nuevaClave,
        Model model) {
    try {
        registroService.restablecerPassword(username, claveTemporal, nuevaClave);
        model.addAttribute("titulo", "Contraseña actualizada");
        model.addAttribute("mensaje", "Ya podés iniciar sesión con tu nueva contraseña.");
        return "registro/salida";
    } catch (IllegalArgumentException e) {
        model.addAttribute("username", username);
        model.addAttribute("claveTemporal", claveTemporal);
        model.addAttribute("error", e.getMessage());
        return "registro/restablecer";
    }
}
}