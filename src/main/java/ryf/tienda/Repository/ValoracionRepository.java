package ryf.tienda.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ryf.tienda.Model.Valoracion;

public interface ValoracionRepository extends JpaRepository<Valoracion, Long> {
    
}
