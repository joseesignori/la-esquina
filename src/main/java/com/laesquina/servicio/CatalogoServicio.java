package com.laesquina.servicio;

import com.laesquina.dominio.Categoria;
import com.laesquina.dominio.Producto;
import com.laesquina.dominio.Proveedor;
import com.laesquina.dominio.excepciones.ReglaNegocioException;
import com.laesquina.repositorio.CategoriaRepositorio;
import com.laesquina.repositorio.ProductoRepositorio;
import com.laesquina.repositorio.ProveedorRepositorio;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Caso de uso: mantenimiento del catálogo (productos, categorías y
 * proveedores). Las altas y cambios las realiza el propietario.
 */
@Service
public class CatalogoServicio {

    private final ProductoRepositorio productoRepositorio;
    private final CategoriaRepositorio categoriaRepositorio;
    private final ProveedorRepositorio proveedorRepositorio;

    public CatalogoServicio(ProductoRepositorio productoRepositorio,
                            CategoriaRepositorio categoriaRepositorio,
                            ProveedorRepositorio proveedorRepositorio) {
        this.productoRepositorio = productoRepositorio;
        this.categoriaRepositorio = categoriaRepositorio;
        this.proveedorRepositorio = proveedorRepositorio;
    }

    /** Lista todos los productos; si hay texto, filtra por código o nombre. */
    @Transactional(readOnly = true)
    public List<Producto> listarProductos(String texto) {
        List<Producto> todos = productoRepositorio.findAll(Sort.by("nombre"));
        if (texto == null || texto.isBlank()) {
            return todos;
        }
        String buscado = texto.trim().toLowerCase(Locale.ROOT);
        List<Producto> filtrados = new ArrayList<>();
        for (Producto p : todos) {
            if (p.getNombre().toLowerCase(Locale.ROOT).contains(buscado)
                    || p.getCodigo().toLowerCase(Locale.ROOT).contains(buscado)) {
                filtrados.add(p);
            }
        }
        return filtrados;
    }

    @Transactional(readOnly = true)
    public Producto obtenerProducto(Integer idProducto) {
        return productoRepositorio.findById(idProducto)
                .orElseThrow(() -> new ReglaNegocioException("Producto no encontrado."));
    }

    @Transactional
    public Producto crearProducto(String codigo, String nombre, Integer idCategoria,
                                  String unidadMedida, BigDecimal precioVenta, Integer stockMinimo) {
        Producto producto = new Producto(codigo, nombre, obtenerCategoria(idCategoria),
                unidadMedida, precioVenta, stockMinimo == null ? 0 : stockMinimo);
        if (productoRepositorio.findByCodigo(producto.getCodigo()).isPresent()) {
            throw new ReglaNegocioException("Ya existe un producto con el código " + producto.getCodigo() + ".");
        }
        return productoRepositorio.save(producto);
    }

    @Transactional
    public Producto actualizarProducto(Integer idProducto, String nombre, Integer idCategoria,
                                       String unidadMedida, BigDecimal precioVenta, Integer stockMinimo) {
        Producto producto = obtenerProducto(idProducto);
        producto.actualizarDatos(nombre, obtenerCategoria(idCategoria), unidadMedida,
                precioVenta, stockMinimo == null ? 0 : stockMinimo);
        return producto;
    }

    /** Activa o desactiva un producto (no se borra para conservar el historial). */
    @Transactional
    public Producto cambiarEstado(Integer idProducto) {
        Producto producto = obtenerProducto(idProducto);
        if (producto.isActivo()) {
            producto.desactivar();
        } else {
            producto.activar();
        }
        return producto;
    }

    @Transactional(readOnly = true)
    public List<Categoria> listarCategorias() {
        return categoriaRepositorio.findAllByOrderByNombreAsc();
    }

    @Transactional
    public Categoria crearCategoria(String nombre) {
        Categoria categoria = new Categoria(nombre);
        if (categoriaRepositorio.existsByNombreIgnoreCase(categoria.getNombre())) {
            throw new ReglaNegocioException("La categoría " + categoria.getNombre() + " ya existe.");
        }
        return categoriaRepositorio.save(categoria);
    }

    @Transactional(readOnly = true)
    public List<Proveedor> listarProveedores() {
        return proveedorRepositorio.findAllByOrderByNombreAsc();
    }

    @Transactional
    public Proveedor crearProveedor(String nombre, String telefono) {
        return proveedorRepositorio.save(new Proveedor(nombre, telefono));
    }

    private Categoria obtenerCategoria(Integer idCategoria) {
        if (idCategoria == null) {
            throw new ReglaNegocioException("Debe elegir una categoría.");
        }
        return categoriaRepositorio.findById(idCategoria)
                .orElseThrow(() -> new ReglaNegocioException("Categoría no encontrada."));
    }
}
