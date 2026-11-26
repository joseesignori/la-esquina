package com.laesquina.repositorio;

import com.laesquina.dominio.Categoria;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a datos de las categorías (Spring Data genera la implementación). */
public interface CategoriaRepositorio extends JpaRepository<Categoria, Integer> {

    List<Categoria> findAllByOrderByNombreAsc();

    boolean existsByNombreIgnoreCase(String nombre);
}
