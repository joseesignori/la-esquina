package com.laesquina.servicio;

import com.laesquina.dominio.Producto;
import com.laesquina.dominio.Venta;
import java.util.List;

/**
 * Resultado de confirmar una venta: la venta registrada y los productos que
 * quedaron con stock igual o inferior al mínimo (alerta de reposición).
 */
public class ResultadoVenta {

    private final Venta venta;
    private final List<Producto> productosEnAlerta;

    public ResultadoVenta(Venta venta, List<Producto> productosEnAlerta) {
        this.venta = venta;
        this.productosEnAlerta = productosEnAlerta;
    }

    public Venta getVenta() {
        return venta;
    }

    public List<Producto> getProductosEnAlerta() {
        return productosEnAlerta;
    }
}
