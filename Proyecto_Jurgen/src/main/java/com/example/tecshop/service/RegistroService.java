package com.example.tecshop.service;

import com.example.tecshop.domain.Usuario;
import com.example.tecshop.repository.UsuarioRepository;
import jakarta.mail.MessagingException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.HtmlUtils;
import org.springframework.web.util.UriComponentsBuilder;
import java.util.concurrent.ConcurrentHashMap;
@Service
public class RegistroService {

    private final CorreoService correoService;
    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final String servidor;
    private final ConcurrentHashMap<String, Recuperacion> recuperaciones =
        new ConcurrentHashMap<>();

private record Recuperacion(String claveCodificada, String passwordAnterior) {
}

    public RegistroService(CorreoService correoService,
            UsuarioService usuarioService,
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            @Value("${servidor.http}") String servidor) {
        this.correoService = correoService;
        this.usuarioService = usuarioService;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.servidor = servidor;
    }

    @Transactional(rollbackFor = MessagingException.class)
    public void crearUsuario(Usuario formulario) throws MessagingException {
        if (formulario.getCorreo() == null || formulario.getCorreo().isBlank()) {
            throw new IllegalArgumentException("El correo es obligatorio para registrarse.");
        }

        long vencimiento = Instant.now().plusSeconds(3600).getEpochSecond();
        String claveTemporal = vencimiento + "-" + UUID.randomUUID();

        var usuario = new Usuario();
        usuario.setUsername(formulario.getUsername());
        usuario.setNombre(formulario.getNombre());
        usuario.setApellidos(formulario.getApellidos());
        usuario.setCorreo(formulario.getCorreo());
        usuario.setTelefono(formulario.getTelefono());
        usuario.setPassword(claveTemporal);
        usuario.setActivo(false);

        usuarioService.save(usuario);

        String enlace = UriComponentsBuilder.fromUriString(servidor)
                .pathSegment("registro", "activacion", "{usuario}", "{clave}")
                .encode()
                .buildAndExpand(usuario.getUsername(), claveTemporal)
                .toUriString();

        String contenido = "<p>Para activar tu cuenta de TecShop, abrí este enlace:</p>"
                + "<p><a href=\"" + HtmlUtils.htmlEscape(enlace) + "\">Activar mi cuenta</a></p>"
                + "<p>El enlace vence en una hora.</p>";

        correoService.enviarCorreoHtml(
                usuario.getCorreo(), "Activá tu cuenta de TecShop", contenido);
    }

    @Transactional
    public void activar(String username, String claveTemporal, String nuevaClave) {
        if (nuevaClave == null || nuevaClave.isBlank()) {
            throw new IllegalArgumentException("Ingresá una contraseña.");
        }

        if (nuevaClave.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("La contraseña supera el máximo de 72 bytes.");
        }

        if (!claveVigente(claveTemporal)) {
            throw new IllegalArgumentException("El enlace de activación es inválido o venció.");
        }

        var usuario = usuarioRepository.findByUsernameAndActivoFalse(username)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El enlace de activación es inválido o venció."));

        if (!passwordEncoder.matches(claveTemporal, usuario.getPassword())) {
            throw new IllegalArgumentException("El enlace de activación es inválido o venció.");
        }

        usuario.setPassword(passwordEncoder.encode(nuevaClave));
        usuario.setActivo(true);
        usuarioRepository.save(usuario);
    }

    private boolean claveVigente(String claveTemporal) {
        if (claveTemporal == null || claveTemporal.length() > 72) {
            return false;
        }

        int separador = claveTemporal.indexOf('-');
        if (separador < 1) {
            return false;
        }

        try {
            long vencimiento = Long.parseLong(claveTemporal.substring(0, separador));
            return Instant.now().getEpochSecond() < vencimiento;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    @Transactional(readOnly = true)
public void solicitarRecuperacion(String username, String correo)
        throws MessagingException {
    var cuenta = usuarioRepository.findByUsernameAndActivoTrue(username);

    if (cuenta.isEmpty() || cuenta.get().getCorreo() == null
            || !cuenta.get().getCorreo().equalsIgnoreCase(correo)) {
        return;
    }

    Usuario usuario = cuenta.get();
    long vencimiento = Instant.now().plusSeconds(3600).getEpochSecond();
    String claveTemporal = vencimiento + "-" + UUID.randomUUID();

    var recuperacion = new Recuperacion(
            passwordEncoder.encode(claveTemporal), usuario.getPassword());

    String enlace = UriComponentsBuilder.fromUriString(servidor)
            .pathSegment("registro", "restablecer", "{usuario}", "{clave}")
            .encode()
            .buildAndExpand(usuario.getUsername(), claveTemporal)
            .toUriString();

    String contenido = "<p>Para cambiar tu contraseña de TecShop, abrí este enlace:</p>"
            + "<p><a href=\"" + HtmlUtils.htmlEscape(enlace)
            + "\">Cambiar contraseña</a></p>"
            + "<p>El enlace vence en una hora.</p>";

    recuperaciones.put(usuario.getUsername(), recuperacion);

    try {
        correoService.enviarCorreoHtml(
                usuario.getCorreo(), "Cambiar contraseña de TecShop", contenido);
    } catch (MessagingException | org.springframework.mail.MailException e) {
        recuperaciones.remove(usuario.getUsername(), recuperacion);
        throw e;
    }
}

@Transactional
public void restablecerPassword(String username, String claveTemporal, String nuevaClave) {
    if (nuevaClave == null || nuevaClave.isBlank()) {
        throw new IllegalArgumentException("Ingresá una contraseña.");
    }

    if (nuevaClave.getBytes(StandardCharsets.UTF_8).length > 72) {
        throw new IllegalArgumentException("La contraseña supera el máximo de 72 bytes.");
    }

    var usuario = usuarioRepository.findLockedByUsernameAndActivoTrue(username)
            .orElseThrow(() -> new IllegalArgumentException(
                    "El enlace de recuperación es inválido o venció."));

    var recuperacion = recuperaciones.get(usuario.getUsername());

    if (!claveVigente(claveTemporal) || recuperacion == null
            || !recuperacion.passwordAnterior().equals(usuario.getPassword())
            || !passwordEncoder.matches(claveTemporal, recuperacion.claveCodificada())) {
        throw new IllegalArgumentException("El enlace de recuperación es inválido o venció.");
    }

    usuario.setPassword(passwordEncoder.encode(nuevaClave));
    usuarioRepository.save(usuario);
}
}