package com.laesquina.repositorio;

import com.laesquina.dominio.Producto;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Acceso a datos de los productos. Las consultas son parametrizadas (sin inyección SQL). */
public interface ProductoRepositorio extends JpaRepository<Producto, Integer> {

    Optional<Producto> findByCodigo(String codigo);

    /** Productos habilitados para vender, ordenados por nombre. */
    List<Producto> findByActivoTrueOrderByNombreAsc();

    /** Regla RN7 / objetivo OE3: productos con stock menor o igual al mínimo. */
    @Query("select p from Producto p where p.activo = true "
            + "and p.stockActual <= p.stockMinimo order by p.nombre")
    List<Producto> buscarEnAlerta();

    /**
     * Carga el producto bloqueando su fila hasta terminar la transacción, para
     * que dos ventas simultáneas no descuenten el mismo stock a la vez.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Producto p where p.idProducto = :id")
    Optional<Producto> buscarParaActualizar(@Param("id") Integer id);
}
