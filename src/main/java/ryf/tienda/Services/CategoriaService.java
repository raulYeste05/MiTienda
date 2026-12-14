package ryf.tienda.Services;

import java.util.List;

import org.springframework.stereotype.Service;

import ryf.tienda.DTO.CategoriaRequestDTO;
import ryf.tienda.DTO.CategoriaResponseDTO;
import ryf.tienda.Mapper.CategoriaMapper;
import ryf.tienda.Model.Categoria;
import ryf.tienda.Repository.CategoriaRepository;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final CategoriaMapper categoriaMapper;

    public CategoriaService(CategoriaRepository categoriaRepository,
                            CategoriaMapper categoriaMapper) {

        this.categoriaRepository = categoriaRepository;
        this.categoriaMapper = categoriaMapper;
    }

    // Crear categoria
    public CategoriaResponseDTO crearCategoria(CategoriaRequestDTO request) {

        Categoria categoria = categoriaMapper.toEntity(request);

        Categoria categoriaGuardada = categoriaRepository.save(categoria);

        return categoriaMapper.toResponseDTO(categoriaGuardada);
    }

    // Actualizar categoria
    public CategoriaResponseDTO actualizarCategoria(
            Long id,
            CategoriaRequestDTO request) {

        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow();

        categoria.setNombre(request.getNombre());

        Categoria categoriaActualizada = categoriaRepository.save(categoria);

        return categoriaMapper.toResponseDTO(categoriaActualizada);
    }

    // Eliminar categoria
    public void eliminarCategoria(Long id) {

        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow();

        categoriaRepository.delete(categoria);
    }

    // Obtener una categoria
    public CategoriaResponseDTO obtenerCategoria(Long id) {

        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow();

        return categoriaMapper.toResponseDTO(categoria);
    }

    // Obtener todas las categorias
    public List<CategoriaResponseDTO> obtenerTodasLasCategorias() {

        List<Categoria> categorias = categoriaRepository.findAll();

        return categoriaMapper.toResponseDTOList(categorias);
    }
}