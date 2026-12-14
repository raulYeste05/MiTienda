package ryf.tienda.Services;

import org.springframework.stereotype.Service;

import ryf.tienda.Mapper.MensajeMapper;
import ryf.tienda.Repository.MensajeRepository;
import ryf.tienda.DTO.MensajeRequestDTO;
import ryf.tienda.DTO.MensajeResponseDTO;
import ryf.tienda.Model.Mensaje;

import java.util.List;

@Service 
public class MensajeService {
    
    private final MensajeRepository mensajeRepository;
    private final MensajeMapper mensajeMapper;

    public MensajeService(MensajeRepository mensajeRepository,
                          MensajeMapper mensajeMapper) {

        this.mensajeRepository = mensajeRepository;
        this.mensajeMapper = mensajeMapper;
    }

    
    // Crear mensaje

    public MensajeResponseDTO crearMensaje(MensajeRequestDTO request) {

        Mensaje mensaje = mensajeMapper.toEntity(request);

        Mensaje mensajeGuardado = mensajeRepository.save(mensaje);

        return mensajeMapper.toResponseDTO(mensajeGuardado);
    }

    // Actualizar mensaje
    public MensajeResponseDTO actualizarMensaje(Long id, MensajeRequestDTO request) {

        Mensaje mensaje = mensajeRepository.findById(id)
                .orElseThrow();

        mensaje.setContenido(request.getContenido());
        mensaje.setFecha(request.getFecha());

        Mensaje mensajeActualizado = mensajeRepository.save(mensaje);

        return mensajeMapper.toResponseDTO(mensajeActualizado);
    }

    // Eliminar mensaje
    public void eliminarMensaje(Long id) {

        Mensaje mensaje = mensajeRepository.findById(id)
                .orElseThrow();

        mensajeRepository.delete(mensaje);
    }

    // Obtener mensaje
    public MensajeResponseDTO obtenerMensaje(Long id) {

        Mensaje mensaje = mensajeRepository.findById(id)
                .orElseThrow();

        return mensajeMapper.toResponseDTO(mensaje);
    }

    // Obtener todos los mensajes
    public List<MensajeResponseDTO> obtenerTodosLosMensajes() {

        List<Mensaje> mensajes = mensajeRepository.findAll();

        return mensajeMapper.toResponseDTOList(mensajes);
    }


}
