package com.example.tecshop.repository;

import com.example.tecshop.domain.Factura;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FacturaRepository extends JpaRepository<Factura, Integer> {

    @Query("""
            SELECT f FROM Factura f
            JOIN FETCH f.usuario u
            LEFT JOIN FETCH f.ventas v
            LEFT JOIN FETCH v.producto
            WHERE f.idFactura = :idFactura AND u.username = :username
            """)
    Optional<Factura> findByIdFacturaConDetalle(
            @Param("idFactura") Integer idFactura,
            @Param("username") String username);
}