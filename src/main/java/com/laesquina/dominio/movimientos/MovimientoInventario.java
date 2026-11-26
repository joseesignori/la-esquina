package com.laesquina.dominio.movimientos;

import com.laesquina.dominio.Formatos;
import com.laesquina.dominio.Producto;
import com.laesquina.dominio.Usuario;
import com.laesquina.dominio.excepciones.ReglaNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * Registro de todo cambio de stock. Es una clase abstracta: no se crea
 * directamente, sino mediante {@link SalidaPorVenta}, {@link EntradaPorReposicion}
 * o {@link AjusteInventario}.
 *
 * <p>Herencia con tabla única ({@code movimiento_inventario}) y columna
 * discriminadora {@code tipo}. La cantidad se guarda con signo: positiva para
 * entradas, negativa para salidas, positiva o negativa para ajustes.</p>
 *
 * <p>Polimorfismo: cada hija implementa {@link #aplicar(Producto)} a su manera.</p>
 */
@Entity
@Table(name = "movimiento_inventario")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo", discriminatorType = DiscriminatorType.STRING, length = 10)
public abstract class MovimientoInventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_movimiento")
    private Integer idMovimiento;

    @Column(name = "fecha", nullable = false)
    private Instant fecha = Instant.now();

    @Column(name = "cantidad", nullable = false)
    private int cantidad;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    protected MovimientoInventario() {
        // requerido por JPA
    }

    /**
     * @param producto producto afectado (RN6)
     * @param cantidad cantidad con signo; no puede ser cero
     * @param usuario  responsable del movimiento (RN6)
     */
    protected MovimientoInventario(Producto producto, int cantidad, Usuario usuario) {
        if (producto == null || usuario == null) {
            throw new ReglaNegocioException(
                    "Todo movimiento debe tener un producto y un usuario responsable (RN6).");
        }
        if (cantidad == 0) {
            throw new ReglaNegocioException("La cantidad del movimiento no puede ser cero.");
        }
        this.producto = producto;
        this.cantidad = cantidad;
        this.usuario = usuario;
    }

    /**
     * Aplica el efecto del movimiento sobre el stock del producto.
     * La salida descuenta, la entrada aumenta y el ajuste corrige.
     */
    public abstract void aplicar(Producto producto);

    /** @return ENTRADA, SALIDA o AJUSTE (coincide con la columna discriminadora). */
    public abstract String getTipo();

    /** @return texto que explica el origen del movimiento (venta, proveedor o motivo). */
    public abstract String getReferencia();

    public String getFechaTexto() {
        return Formatos.fechaHora(fecha);
    }

    public Integer getIdMovimiento() {
        return idMovimiento;
    }

    public Instant getFecha() {
        return fecha;
    }

    public int getCantidad() {
        return cantidad;
    }

    public Producto getProducto() {
        return producto;
    }

    public Usuario getUsuario() {
        return usuario;
    }
}
