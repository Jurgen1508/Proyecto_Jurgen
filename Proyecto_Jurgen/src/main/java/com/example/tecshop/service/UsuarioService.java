package com.example.tecshop.service;

import com.example.tecshop.domain.Usuario;
import com.example.tecshop.repository.RolRepository;
import com.example.tecshop.repository.UsuarioRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository,
            RolRepository rolRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<Usuario> getUsuarios(boolean activo) {
        if (activo) {
            return usuarioRepository.findByActivoTrue();
        }
        return usuarioRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuario(Integer idUsuario) {
        return usuarioRepository.findById(idUsuario);
    }

    @Transactional
    public void save(Usuario formulario) {
        boolean esNuevo = formulario.getIdUsuario() == null;
        Usuario usuario;

        if (esNuevo) {
            if (formulario.getPassword() == null || formulario.getPassword().isBlank()) {
                throw new IllegalArgumentException(
                        "La contraseña es obligatoria para nuevos usuarios.");
            }

            var rol = rolRepository.findByRol("USER")
                    .orElseThrow(() -> new IllegalStateException(
                            "El rol USER no está registrado."));
            usuario = new Usuario();
            usuario.getRoles().add(rol);
        } else {
            usuario = usuarioRepository.findById(formulario.getIdUsuario())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "El usuario que querés modificar no existe."));
        }

        usuario.setUsername(formulario.getUsername());
        usuario.setNombre(formulario.getNombre());
        usuario.setApellidos(formulario.getApellidos());
        usuario.setCorreo(formulario.getCorreo());
        usuario.setTelefono(formulario.getTelefono());
        usuario.setActivo(formulario.isActivo());

        if (formulario.getPassword() != null && !formulario.getPassword().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(formulario.getPassword()));
        }

        usuarioRepository.save(usuario);
    }

    @Transactional
    public void delete(Integer idUsuario) {
        if (!usuarioRepository.existsById(idUsuario)) {
            throw new IllegalArgumentException(
                    "El usuario con ID " + idUsuario + " no existe.");
        }

        try {
            usuarioRepository.deleteById(idUsuario);
            usuarioRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException(
                    "No se puede eliminar el usuario. Tiene datos asociados.", e);
        }
    }
}