package com.laesquina.servicio;

import com.laesquina.dominio.DetalleVenta;
import com.laesquina.dominio.Producto;
import com.laesquina.dominio.Usuario;
import com.laesquina.dominio.Venta;
import com.laesquina.dominio.excepciones.ReglaNegocioException;
import com.laesquina.dominio.movimientos.SalidaPorVenta;
import com.laesquina.repositorio.MovimientoRepositorio;
import com.laesquina.repositorio.ProductoRepositorio;
import com.laesquina.repositorio.UsuarioRepositorio;
import com.laesquina.repositorio.VentaRepositorio;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Caso de uso: registro de ventas (OE1 y OE2). Coordina el dominio y los
 * repositorios; las reglas del negocio viven en las clases del dominio.
 */
@Service
public class VentaServicio {

    private final VentaRepositorio ventaRepositorio;
    private final ProductoRepositorio productoRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final MovimientoRepositorio movimientoRepositorio;

    public VentaServicio(VentaRepositorio ventaRepositorio,
                         ProductoRepositorio productoRepositorio,
                         UsuarioRepositorio usuarioRepositorio,
                         MovimientoRepositorio movimientoRepositorio) {
        this.ventaRepositorio = ventaRepositorio;
        this.productoRepositorio = productoRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.movimientoRepositorio = movimientoRepositorio;
    }

    /**
     * Valida una línea antes de agregarla al carrito: el producto debe estar
     * activo y alcanzar el stock para la cantidad total pedida. Si no alcanza,
     * lanza una excepción y la línea no se agrega.
     *
     * @param cantidadEnCarrito unidades de ese producto que ya están en el carrito
     * @param cantidadNueva     unidades que se quieren agregar ahora
     */
    @Transactional(readOnly = true)
    public Producto validarLinea(Integer idProducto, int cantidadEnCarrito, int cantidadNueva) {
        Producto producto = obtenerProductoActivo(idProducto);
        if (cantidadNueva <= 0) {
            throw new ReglaNegocioException("La cantidad debe ser mayor que cero.");
        }
        producto.verificarStock(cantidadEnCarrito + cantidadNueva);
        return producto;
    }

    /**
     * Confirma la venta en una sola transacción (RN4): registra la venta y su
     * detalle, descuenta el stock y crea un movimiento de salida por cada
     * línea. Si algo falla, no se guarda nada.
     *
     * @param lineas        mapa idProducto -> cantidad
     * @param nombreUsuario usuario que confirma la venta
     */
    @Transactional
    public ResultadoVenta confirmarVenta(Map<Integer, Integer> lineas, String nombreUsuario) {
        if (lineas == null || lineas.isEmpty()) {
            throw new ReglaNegocioException("Agregue al menos un producto antes de confirmar la venta (RN2).");
        }
        Usuario usuario = usuarioRepositorio.findByUsuario(nombreUsuario)
                .orElseThrow(() -> new ReglaNegocioException("Usuario no válido."));

        Venta venta = new Venta(usuario);
        // Se bloquean los productos en orden de id para evitar bloqueos cruzados.
        Map<Integer, Integer> ordenadas = new TreeMap<>(lineas);
        for (Map.Entry<Integer, Integer> linea : ordenadas.entrySet()) {
            Producto producto = productoRepositorio.buscarParaActualizar(linea.getKey())
                    .orElseThrow(() -> new ReglaNegocioException("Producto no encontrado."));
            if (!producto.isActivo()) {
                throw new ReglaNegocioException("El producto " + producto.getNombre() + " no está disponible.");
            }
            venta.agregarDetalle(producto, linea.getValue());
        }
        venta.confirmar();
        ventaRepositorio.save(venta);

        List<Producto> enAlerta = new ArrayList<>();
        for (DetalleVenta detalle : venta.getDetalles()) {
            SalidaPorVenta salida = new SalidaPorVenta(detalle, usuario);
            salida.aplicar(detalle.getProducto());
            movimientoRepositorio.save(salida);
            if (detalle.getProducto().esStockBajo()) {
                enAlerta.add(detalle.getProducto());
            }
        }
        return new ResultadoVenta(venta, enAlerta);
    }

    /** Busca una venta por su número. */
    @Transactional(readOnly = true)
    public Venta obtener(Integer idVenta) {
        return ventaRepositorio.findById(idVenta)
                .orElseThrow(() -> new ReglaNegocioException("No existe la venta solicitada."));
    }

    /** Productos que se pueden vender (activos), ordenados por nombre. */
    @Transactional(readOnly = true)
    public List<Producto> productosDisponibles() {
        return productoRepositorio.findByActivoTrueOrderByNombreAsc();
    }

    /** Busca un producto activo o lanza una excepción de negocio. */
    @Transactional(readOnly = true)
    public Producto obtenerProductoActivo(Integer idProducto) {
        if (idProducto == null) {
            throw new ReglaNegocioException("Debe elegir un producto.");
        }
        Producto producto = productoRepositorio.findById(idProducto)
                .orElseThrow(() -> new ReglaNegocioException("Producto no encontrado."));
        if (!producto.isActivo()) {
            throw new ReglaNegocioException("El producto " + producto.getNombre() + " no está disponible.");
        }
        return producto;
    }
}
