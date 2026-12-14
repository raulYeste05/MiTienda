package ryf.tienda.Mapper;

import ryf.tienda.DTO.DetallePedidoRequestDTO;
import ryf.tienda.DTO.DetallePedidoResponseDTO;
import ryf.tienda.Model.DetallePedido;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;



@Component 
public class DetallePedidoMapper {

    public DetallePedido toEntity(DetallePedidoRequestDTO requestDTO) {
        DetallePedido detallePedido = new DetallePedido();
        detallePedido.setPrecio(requestDTO.getPrecio());
        detallePedido.setCantidad(requestDTO.getCantidad());
        detallePedido.setDescripcion(requestDTO.getDescripcion());
        return detallePedido;
    }

    public DetallePedidoResponseDTO toResponseDTO(DetallePedido detallePedido) {

        DetallePedidoResponseDTO responseDTO = new DetallePedidoResponseDTO();

        responseDTO.setId(detallePedido.getId());
        responseDTO.setPrecio(detallePedido.getPrecio());
        responseDTO.setCantidad(detallePedido.getCantidad());
        responseDTO.setDescripcion(detallePedido.getDescripcion());

        responseDTO.setIdPedido(detallePedido.getPedido().getId());
        responseDTO.setIdProducto(detallePedido.getProducto().getId());

        return responseDTO;
    }

    // Obtener todos los detalles pedidos
    public List<DetallePedidoResponseDTO> toResponseDTOList(List<DetallePedido> detallesPedidos) {

        List<DetallePedidoResponseDTO> responses = new ArrayList<>();

        for (DetallePedido detallePedido : detallesPedidos) {
            responses.add(toResponseDTO(detallePedido));
        }

        return responses;
    }

    
}
