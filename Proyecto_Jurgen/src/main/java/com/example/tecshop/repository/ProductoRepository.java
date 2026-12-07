package com.example.tecshop.repository;

import com.example.tecshop.domain.Producto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    List<Producto> findByActivoTrue();
    List<Producto> findByPrecioBetweenOrderByPrecioAsc(
        BigDecimal precioInf, BigDecimal precioSup);
}