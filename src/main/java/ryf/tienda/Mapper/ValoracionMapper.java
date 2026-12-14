
package ryf.tienda.Mapper;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

import ryf.tienda.DTO.ValoracionRequestDTO;
import ryf.tienda.DTO.ValoracionResponseDTO;
import ryf.tienda.Model.Valoracion;




@Component
public class ValoracionMapper {

    public Valoracion toEntity(ValoracionRequestDTO requestDTO) {
        Valoracion valoracion = new Valoracion();
        valoracion.setPuntuacion(requestDTO.getPuntuacion());
        valoracion.setComentario(requestDTO.getComentario());

        return valoracion;
    }

    public ValoracionResponseDTO toResponseDTO(Valoracion valoracion) {
        ValoracionResponseDTO responseDTO = new ValoracionResponseDTO();
        responseDTO.setId(valoracion.getId());
        responseDTO.setPuntuacion(valoracion.getPuntuacion());
        responseDTO.setComentario(valoracion.getComentario());
        responseDTO.setFecha(valoracion.getFecha());

        responseDTO.setIdAutor(valoracion.getAutor().getId());
        responseDTO.setIdValorado(valoracion.getValorado().getId());
        responseDTO.setIdProducto(valoracion.getProducto().getId());
        responseDTO.setIdPedido(valoracion.getPedido().getId());
        
        return responseDTO;
    }

    // Obtener todos los valoraciones
    public List<ValoracionResponseDTO> toResponseDTOList(List<Valoracion> valoraciones) {

        List<ValoracionResponseDTO> responses = new ArrayList<>();

        for (Valoracion valoracion : valoraciones) {
            responses.add(toResponseDTO(valoracion));
        }

        return responses;
    }
    
}
