package ryf.tienda.Mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;
import ryf.tienda.DTO.CategoriaRequestDTO;
import ryf.tienda.DTO.CategoriaResponseDTO;
import ryf.tienda.Model.Categoria;


@Component
public class CategoriaMapper {


    public Categoria toEntity(CategoriaRequestDTO requestDTO) {
        Categoria categoria = new Categoria();
        categoria.setNombre(requestDTO.getNombre());
        return categoria;
    }

    public CategoriaResponseDTO toResponseDTO(Categoria categoria) {
        CategoriaResponseDTO responseDTO = new CategoriaResponseDTO();
        responseDTO.setId(categoria.getId());
        responseDTO.setNombre(categoria.getNombre());
        return responseDTO;
    }

      public List<CategoriaResponseDTO> toResponseDTOList(List<Categoria> categorias) {

        List<CategoriaResponseDTO> responses = new ArrayList<>();

        for (Categoria categoria : categorias) {
            responses.add(toResponseDTO(categoria));
        }

        return responses;
    }
    
}
