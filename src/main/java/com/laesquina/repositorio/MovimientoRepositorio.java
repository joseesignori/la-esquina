package com.laesquina.repositorio;

import com.laesquina.dominio.movimientos.MovimientoInventario;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a datos de los movimientos de inventario (entradas, salidas y ajustes). */
public interface MovimientoRepositorio extends JpaRepository<MovimientoInventario, Integer> {

    /** Últimos 200 movimientos, del más reciente al más antiguo. */
    List<MovimientoInventario> findTop200ByOrderByIdMovimientoDesc();
}
