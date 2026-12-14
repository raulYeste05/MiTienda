package ryf.tienda.Services;

import org.springframework.stereotype.Service;

import java.util.List;

import ryf.tienda.Mapper.DetallePedidoMapper;
import ryf.tienda.Repository.DetallePedidoRepository;
import ryf.tienda.Repository.PedidoRepository;
import ryf.tienda.Repository.ProductoRepository;
import ryf.tienda.DTO.DetallePedidoRequestDTO;
import ryf.tienda.DTO.DetallePedidoResponseDTO;
import ryf.tienda.Model.DetallePedido;
import ryf.tienda.Model.Pedido;
import ryf.tienda.Model.Producto;

@Service 
public class DetallePedidoService {

    private final DetallePedidoRepository detallePedidoRepository;
    private final DetallePedidoMapper detallePedidoMapper;
    private final ProductoRepository productoRepository;
    private final PedidoRepository pedidoRepository;


    public DetallePedidoService(DetallePedidoRepository detallePedidoRepository,
                                 DetallePedidoMapper detallePedidoMapper,
                                 ProductoRepository productoRepository,
                                 PedidoRepository pedidoRepository) {

        this.detallePedidoRepository = detallePedidoRepository;
        this.detallePedidoMapper = detallePedidoMapper;
        this.productoRepository = productoRepository;
        this.pedidoRepository = pedidoRepository;
    }

    // Crear detalle pedido
    
    public DetallePedidoResponseDTO crearDetallePedido(
            DetallePedidoRequestDTO request) {

        DetallePedido detallePedido = detallePedidoMapper.toEntity(request);

        Pedido pedido = pedidoRepository.findById(request.getIdPedido())
                .orElseThrow();

        Producto producto = productoRepository.findById(request.getIdProducto())
                .orElseThrow();

        detallePedido.setPedido(pedido);
        detallePedido.setProducto(producto);

        DetallePedido detallePedidoGuardado =
                detallePedidoRepository.save(detallePedido);

        return detallePedidoMapper.toResponseDTO(detallePedidoGuardado);
    }

    // Actualizar detalle pedido
    public DetallePedidoResponseDTO actualizarDetallePedido(Long id,
            DetallePedidoRequestDTO request) {

        DetallePedido detallePedido = detallePedidoRepository.findById(id)
                .orElseThrow();

        detallePedido.setPrecio(request.getPrecio());
        detallePedido.setCantidad(request.getCantidad());
        detallePedido.setDescripcion(request.getDescripcion());

        DetallePedido detallePedidoGuardado =
                detallePedidoRepository.save(detallePedido);

        return detallePedidoMapper.toResponseDTO(detallePedidoGuardado);
    }

    // Eliminar detalle pedido
    public void eliminarDetallePedido(Long id) {

        DetallePedido detallePedido = detallePedidoRepository.findById(id)
                .orElseThrow();

        detallePedidoRepository.delete(detallePedido);
    }

    // Obtener detalle pedido
    public DetallePedidoResponseDTO obtenerDetallePedido(Long id) {

        DetallePedido detallePedido = detallePedidoRepository.findById(id)
                .orElseThrow();

        return detallePedidoMapper.toResponseDTO(detallePedido);
    }

    // Obtener todos los detalles pedidos
    public List<DetallePedidoResponseDTO> obtenerTodosLosDetallesPedidos() {

        List<DetallePedido> detallesPedidos = detallePedidoRepository.findAll();

        return detallePedidoMapper.toResponseDTOList(detallesPedidos);
    }
    
}
