package ryf.tienda.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ryf.tienda.Model.Favorito;

public interface FavoritoRepository extends JpaRepository<Favorito, Long> {
    
}
