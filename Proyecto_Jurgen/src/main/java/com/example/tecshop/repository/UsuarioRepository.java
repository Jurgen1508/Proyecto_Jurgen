package com.example.tecshop.repository;

import com.example.tecshop.domain.Usuario;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByUsernameAndActivoTrue(String username);

    List<Usuario> findByActivoTrue();

    Optional<Usuario> findByUsername(String username);

    Optional<Usuario> findByUsernameAndPassword(String username, String password);

    Optional<Usuario> findByUsernameOrCorreo(String username, String correo);

    boolean existsByUsernameOrCorreo(String username, String correo);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Usuario> findByUsernameAndActivoFalse(String username);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
Optional<Usuario> findLockedByUsernameAndActivoTrue(String username);
}