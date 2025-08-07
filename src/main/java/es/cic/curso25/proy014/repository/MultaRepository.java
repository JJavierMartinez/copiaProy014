package es.cic.curso25.proy014.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import es.cic.curso25.proy014.model.Multa;
import java.util.List;

public interface MultaRepository extends JpaRepository<Multa, Long>{
    List<Multa> findByCocheId(Long cocheId);
}
