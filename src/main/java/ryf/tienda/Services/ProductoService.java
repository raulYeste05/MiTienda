
package ryf.tienda.Services;

import org.springframework.stereotype.Service;

import ryf.tienda.Mapper.ProductoMapper;
import ryf.tienda.Repository.CategoriaRepository;
import ryf.tienda.Repository.ProductoRepository;
import ryf.tienda.Repository.UsuarioRepository;
import ryf.tienda.DTO.ProductoRequestDTO;
import ryf.tienda.DTO.ProductoResponseDTO;
import ryf.tienda.Model.Categoria;
import ryf.tienda.Model.Producto;
import ryf.tienda.Model.Usuario;
import ryf.tienda.Model.ENUM.EstadoProducto;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final ProductoMapper productoMapper;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final ImagenProductoService imagenProductoService;

    public ProductoService(ProductoRepository productoRepository,
                           ProductoMapper productoMapper,
                           UsuarioRepository usuarioRepository,
                           CategoriaRepository categoriaRepository,
                           ImagenProductoService imagenProductoService     ) {

        this.productoRepository = productoRepository;
        this.productoMapper = productoMapper;
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.imagenProductoService = imagenProductoService;
    }

    // Crear producto
    public ProductoResponseDTO crearProducto(
            ProductoRequestDTO request, String emailUsuario) {

        // Obtener el usuario que ha iniciado sesión
        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Comprobar que existe la categoría
        Categoria categoria = categoriaRepository.findById(request.getIdCategoria())
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));

        // Convertir el DTO en entidad
        Producto producto = productoMapper.toEntity(request);

        // Asignar los datos que controla el backend
        producto.setUsuario(usuario);
        producto.setCategoria(categoria);
        producto.setFechaPublicacion(LocalDateTime.now());
        producto.setEstado(EstadoProducto.DISPONIBLE);

        // Guardar producto
        Producto productoGuardado = productoRepository.save(producto);

        return productoMapper.toResponseDTO(productoGuardado);
    }

    // Actualizar producto
    public ProductoResponseDTO actualizarProducto(
            Long id, ProductoRequestDTO request,
            String emailUsuario, boolean esAdmin) {

        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        comprobarPermiso(producto, emailUsuario, esAdmin);

        producto.setTitulo(request.getTitulo());
        producto.setDescripcion(request.getDescripcion());
        producto.setPrecio(request.getPrecio());
        producto.setUbicacion(request.getUbicacion());

        // Actualizar categoría
        Categoria categoria = categoriaRepository.findById(request.getIdCategoria())
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));

        producto.setCategoria(categoria);

        Producto productoActualizado = productoRepository.save(producto);

        return productoMapper.toResponseDTO(productoActualizado);
    }



    // Eliminar producto
        public void eliminarProducto(
                Long id, String emailUsuario, boolean esAdmin) {

        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        // Comprobar que el usuario sea el propietario o administrador
        comprobarPermiso(producto, emailUsuario, esAdmin);

        // Eliminar primero las fotografías físicas y sus registros
        imagenProductoService.eliminarImagenesProducto(id);

        // Eliminar el producto
        productoRepository.delete(producto);
        }


    // Comprobar que el usuario es propietario o administrador
    private void comprobarPermiso(
            Producto producto, String emailUsuario, boolean esAdmin) {

        boolean esPropietario =
                producto.getUsuario().getEmail().equals(emailUsuario);

        if (!esPropietario && !esAdmin) {
            throw new RuntimeException(
                    "No tienes permiso para modificar este producto");
        }
    }

    // Obtener producto
    public ProductoResponseDTO obtenerProducto(Long id) {

        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        return productoMapper.toResponseDTO(producto);
    }

    // Obtener todos los productos
    public List<ProductoResponseDTO> obtenerTodosLosProductos() {

        List<Producto> productos = productoRepository.findAll();

        return productoMapper.toResponseDTOList(productos);
    }

    //Obtener los producto de un cliente

    public List<ProductoResponseDTO> obtenerMisProductos(String emailUsuario) {

    List<Producto> productos =
            productoRepository.findByUsuario_Email(emailUsuario);

    return productoMapper.toResponseDTOList(productos);
}
}
