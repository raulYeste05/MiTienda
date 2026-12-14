package ryf.tienda.Mapper;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import ryf.tienda.DTO.MensajeRequestDTO;
import ryf.tienda.DTO.MensajeResponseDTO;
import ryf.tienda.Model.Mensaje;

@Component 
public class MensajeMapper {

    public Mensaje toEntity(MensajeRequestDTO requestDTO) {
        Mensaje mensaje = new Mensaje();
        mensaje.setContenido(requestDTO.getContenido());
        mensaje.setFecha(requestDTO.getFecha());
        return mensaje;
    }

    public MensajeResponseDTO toResponseDTO(Mensaje mensaje) {
        MensajeResponseDTO responseDTO = new MensajeResponseDTO();
        responseDTO.setId(mensaje.getId());
        responseDTO.setContenido(mensaje.getContenido());
        responseDTO.setFecha(mensaje.getFecha());
        return responseDTO;
    }

    // Obtener todos los mensajes
    public List<MensajeResponseDTO> toResponseDTOList(List<Mensaje> mensajes) {

        List<MensajeResponseDTO> responses = new ArrayList<>();

        for (Mensaje mensaje : mensajes) {
            responses.add(toResponseDTO(mensaje));
        }

        return responses;
    }
    
}
