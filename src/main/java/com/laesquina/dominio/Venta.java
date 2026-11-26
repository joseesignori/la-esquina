package com.laesquina.dominio;

import com.laesquina.dominio.excepciones.ReglaNegocioException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Operación de venta realizada por un usuario. Reúne sus detalles
 * (composición) y calcula el total a partir de los subtotales (OE1).
 */
@Entity
@Table(name = "venta")
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_venta")
    private Integer idVenta;

    @Column(name = "fecha", nullable = false)
    private Instant fecha = Instant.now();

    @Column(name = "total", nullable = false, precision = 10, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleVenta> detalles = new ArrayList<>();

    protected Venta() {
        // requerido por JPA
    }

    public Venta(Usuario usuario) {
        this.usuario = usuario;
    }

    /**
     * Agrega una línea a la venta. Si el producto ya estaba, suma la cantidad.
     * Verifica que alcance el stock (el aviso evita agregar la línea) y que la
     * cantidad sea mayor que cero (RN2).
     *
     * @return la línea creada o actualizada
     */
    public DetalleVenta agregarDetalle(Producto producto, int cantidad) {
        if (cantidad <= 0) {
            throw new ReglaNegocioException("La cantidad de cada línea debe ser mayor que cero (RN2).");
        }
        DetalleVenta existente = buscarDetalle(producto);
        int cantidadTotal = cantidad + (existente == null ? 0 : existente.getCantidad());
        producto.verificarStock(cantidadTotal);

        if (existente != null) {
            existente.cambiarCantidad(cantidadTotal);
            return existente;
        }
        DetalleVenta nuevo = new DetalleVenta(this, producto, cantidad);
        detalles.add(nuevo);
        return nuevo;
    }

    private DetalleVenta buscarDetalle(Producto producto) {
        for (DetalleVenta d : detalles) {
            if (d.getProducto() == producto
                    || (d.getProducto().getIdProducto() != null
                    && d.getProducto().getIdProducto().equals(producto.getIdProducto()))) {
                return d;
            }
        }
        return null;
    }

    /** @return suma de los subtotales de todas las líneas. */
    public BigDecimal calcularTotal() {
        BigDecimal suma = BigDecimal.ZERO;
        for (DetalleVenta d : detalles) {
            suma = suma.add(d.getSubtotal());
        }
        return suma;
    }

    /**
     * Cierra la venta: exige al menos un detalle (RN2), calcula el total y
     * fija la fecha de confirmación.
     */
    public void confirmar() {
        if (detalles.isEmpty()) {
            throw new ReglaNegocioException("La venta debe tener al menos un producto (RN2).");
        }
        this.total = calcularTotal();
        this.fecha = Instant.now();
    }

    /** Fecha y hora de la venta en hora de Lima, lista para mostrar. */
    public String getFechaTexto() {
        return Formatos.fechaHora(fecha);
    }

    /** Solo la hora de la venta, en hora de Lima. */
    public String getHoraTexto() {
        return Formatos.hora(fecha);
    }

    public Integer getIdVenta() {
        return idVenta;
    }

    public Instant getFecha() {
        return fecha;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public List<DetalleVenta> getDetalles() {
        return detalles;
    }
}
