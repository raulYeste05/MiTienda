package ryf.tienda.Mapper;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

import ryf.tienda.DTO.PedidoRequestDTO;
import ryf.tienda.DTO.PedidoResponseDTO;
import ryf.tienda.Model.Pedido;
import ryf.tienda.Model.ENUM.EstadoPedido;


@Component 
public class PedidoMapper {

    public Pedido toEntity(PedidoRequestDTO requestDTO) {
        Pedido pedido = new Pedido();
        pedido.setFecha(requestDTO.getFecha());
        pedido.setEstado(EstadoPedido.valueOf(requestDTO.getEstado()));
        pedido.setTotal(requestDTO.getTotal());
        return pedido;
    }

    public PedidoResponseDTO toResponseDTO(Pedido pedido) {
        PedidoResponseDTO responseDTO = new PedidoResponseDTO();
        responseDTO.setId(pedido.getId());
        responseDTO.setFecha(pedido.getFecha());
        responseDTO.setEstado(pedido.getEstado().toString());
        responseDTO.setTotal(pedido.getTotal());

        responseDTO.setIdUsuario(pedido.getUsuario().getId());
        return responseDTO;
    }

    // Obtener todos los pedidos
    public List<PedidoResponseDTO> toResponseDTOList(List<Pedido> pedidos) {

        List<PedidoResponseDTO> responses = new ArrayList<>();

        for (Pedido pedido : pedidos) {
            responses.add(toResponseDTO(pedido));
        }

        return responses;
    }

    
}
