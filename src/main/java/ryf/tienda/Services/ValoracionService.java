package ryf.tienda.Services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import ryf.tienda.DTO.ValoracionRequestDTO;
import ryf.tienda.DTO.ValoracionResponseDTO;
import ryf.tienda.Mapper.ValoracionMapper;
import ryf.tienda.Model.Valoracion;
import ryf.tienda.Model.Usuario;
import ryf.tienda.Model.Producto;
import ryf.tienda.Model.Pedido;
import ryf.tienda.Repository.ValoracionRepository;
import ryf.tienda.Repository.UsuarioRepository;
import ryf.tienda.Repository.ProductoRepository;
import ryf.tienda.Repository.PedidoRepository;

@Service
public class ValoracionService {

    private final ValoracionRepository valoracionRepository;
    private final ValoracionMapper valoracionMapper;
    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;
    private final PedidoRepository pedidoRepository;

    public ValoracionService(
            ValoracionRepository valoracionRepository,
            ValoracionMapper valoracionMapper,
            UsuarioRepository usuarioRepository,
            ProductoRepository productoRepository,
            PedidoRepository pedidoRepository) {

        this.valoracionRepository = valoracionRepository;
        this.valoracionMapper = valoracionMapper;
        this.usuarioRepository = usuarioRepository;
        this.productoRepository = productoRepository;
        this.pedidoRepository = pedidoRepository;
    }

    // Crear valoración
    public ValoracionResponseDTO crearValoracion(
            ValoracionRequestDTO request) {

        Valoracion valoracion = valoracionMapper.toEntity(request);

        // Buscar el autor
        Usuario autor = usuarioRepository.findById(request.getIdAutor())
                .orElseThrow(() ->
                    new RuntimeException("No se ha encontrado el autor"));

        // Buscar el usuario valorado
        Usuario valorado = usuarioRepository.findById(request.getIdValorado())
                .orElseThrow(() ->
                    new RuntimeException("No se ha encontrado el usuario valorado"));

        // Buscar el producto
        Producto producto = productoRepository.findById(request.getIdProducto())
                .orElseThrow(() ->
                    new RuntimeException("No se ha encontrado el producto"));

        // Buscar el pedido
        Pedido pedido = pedidoRepository.findById(request.getIdPedido())
                .orElseThrow(() ->
                    new RuntimeException("No se ha encontrado el pedido"));

        // Asignar las relaciones
        valoracion.setAutor(autor);
        valoracion.setValorado(valorado);
        valoracion.setProducto(producto);
        valoracion.setPedido(pedido);

        // Generar la fecha en el servidor
        valoracion.setFecha(LocalDateTime.now());

        // Guardar en la base de datos
        Valoracion valoracionGuardada =
                valoracionRepository.save(valoracion);

        return valoracionMapper.toResponseDTO(valoracionGuardada);
    }

    // Actualizar valoración
    public ValoracionResponseDTO actualizarValoracion(
            Long id, ValoracionRequestDTO request) {

        Valoracion valoracion = valoracionRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("No se ha encontrado la valoración"));

        valoracion.setPuntuacion(request.getPuntuacion());
        valoracion.setComentario(request.getComentario());

        // No modificamos la fecha original ni las relaciones
        Valoracion valoracionActualizada =
                valoracionRepository.save(valoracion);

        return valoracionMapper.toResponseDTO(valoracionActualizada);
    }

    // Eliminar valoración
    public void eliminarValoracion(Long id) {

        Valoracion valoracion = valoracionRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("No se ha encontrado la valoración"));

        valoracionRepository.delete(valoracion);
    }

    // Obtener valoración por ID
    public ValoracionResponseDTO obtenerValoracion(Long id) {

        Valoracion valoracion = valoracionRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("No se ha encontrado la valoración"));

        return valoracionMapper.toResponseDTO(valoracion);
    }

    // Obtener todas las valoraciones
    public List<ValoracionResponseDTO> obtenerTodosLosValoraciones() {

        List<Valoracion> valoraciones = valoracionRepository.findAll();

        return valoracionMapper.toResponseDTOList(valoraciones);
    }
}

