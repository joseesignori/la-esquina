package com.laesquina.dominio;

import com.laesquina.dominio.excepciones.ReglaNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/**
 * Artículo a la venta. Conoce su precio, su stock actual y su stock mínimo.
 *
 * <p>Encapsulamiento: {@code stockActual} es privado y solo cambia mediante
 * {@link #descontarStock(int)} y {@link #aumentarStock(int)}, que impiden
 * dejarlo en negativo (RN1).</p>
 */
@Entity
@Table(name = "producto")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    private Integer idProducto;

    @Column(name = "codigo", nullable = false, unique = true, length = 20)
    private String codigo;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_categoria", nullable = false)
    private Categoria categoria;

    @Column(name = "unidad_medida", nullable = false, length = 20)
    private String unidadMedida;

    @Column(name = "precio_venta", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioVenta;

    @Column(name = "stock_actual", nullable = false)
    private int stockActual;

    @Column(name = "stock_minimo", nullable = false)
    private int stockMinimo;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    protected Producto() {
        // requerido por JPA
    }

    /**
     * Crea un producto nuevo. El stock inicial es cero: las existencias se
     * cargan después con una entrada por reposición o un ajuste, para que
     * quede registro del movimiento.
     */
    public Producto(String codigo, String nombre, Categoria categoria,
                    String unidadMedida, BigDecimal precioVenta, int stockMinimo) {
        if (codigo == null || codigo.isBlank()) {
            throw new ReglaNegocioException("El código del producto es obligatorio.");
        }
        this.codigo = codigo.trim().toUpperCase();
        this.stockActual = 0;
        this.activo = true;
        actualizarDatos(nombre, categoria, unidadMedida, precioVenta, stockMinimo);
    }

    /**
     * Cambia los datos editables del producto (no el stock ni el código).
     * Un cambio de precio solo afecta a las ventas futuras (RN3).
     */
    public void actualizarDatos(String nombre, Categoria categoria, String unidadMedida,
                                BigDecimal precioVenta, int stockMinimo) {
        if (nombre == null || nombre.isBlank()) {
            throw new ReglaNegocioException("El nombre del producto es obligatorio.");
        }
        if (categoria == null) {
            throw new ReglaNegocioException("Debe elegir una categoría.");
        }
        if (unidadMedida == null || unidadMedida.isBlank()) {
            throw new ReglaNegocioException("La unidad de medida es obligatoria.");
        }
        if (precioVenta == null || precioVenta.signum() <= 0) {
            throw new ReglaNegocioException("El precio de venta debe ser mayor que cero.");
        }
        if (stockMinimo < 0) {
            throw new ReglaNegocioException("El stock mínimo no puede ser negativo.");
        }
        this.nombre = nombre.trim();
        this.categoria = categoria;
        this.unidadMedida = unidadMedida.trim();
        this.precioVenta = precioVenta.setScale(2, java.math.RoundingMode.HALF_UP);
        this.stockMinimo = stockMinimo;
    }

    /** @return true si hay al menos {@code cantidad} unidades disponibles. */
    public boolean hayStock(int cantidad) {
        return cantidad > 0 && stockActual >= cantidad;
    }

    /**
     * Verifica que haya stock suficiente y, si no, lanza una excepción con
     * el mensaje que ve la persona en pantalla.
     */
    public void verificarStock(int cantidad) {
        if (cantidad <= 0) {
            throw new ReglaNegocioException("La cantidad debe ser mayor que cero.");
        }
        if (!hayStock(cantidad)) {
            throw new ReglaNegocioException("Stock insuficiente de " + nombre
                    + ": solo hay " + stockActual + " disponibles (se solicitan "
                    + cantidad + ").");
        }
    }

    /**
     * Resta unidades del stock. Regla RN1: el stock nunca puede quedar negativo.
     */
    public void descontarStock(int cantidad) {
        verificarStock(cantidad);
        stockActual -= cantidad;
    }

    /** Suma unidades al stock (entradas por reposición o ajustes positivos). */
    public void aumentarStock(int cantidad) {
        if (cantidad <= 0) {
            throw new ReglaNegocioException("La cantidad a sumar debe ser mayor que cero.");
        }
        stockActual += cantidad;
    }

    /** Regla RN7: el producto está en alerta si su stock es menor o igual al mínimo. */
    public boolean esStockBajo() {
        return stockActual <= stockMinimo;
    }

    public void activar() {
        this.activo = true;
    }

    public void desactivar() {
        this.activo = false;
    }

    public Integer getIdProducto() {
        return idProducto;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public String getUnidadMedida() {
        return unidadMedida;
    }

    public BigDecimal getPrecioVenta() {
        return precioVenta;
    }

    public int getStockActual() {
        return stockActual;
    }

    public int getStockMinimo() {
        return stockMinimo;
    }

    public boolean isActivo() {
        return activo;
    }
}
