package ryf.tienda.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ryf.tienda.Model.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

}
