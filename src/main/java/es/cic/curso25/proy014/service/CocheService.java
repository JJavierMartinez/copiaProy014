package es.cic.curso25.proy014.service;

import es.cic.curso25.proy014.model.Coche;
import es.cic.curso25.proy014.repository.CocheRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Transactional
@Service
public class CocheService {

    private static final Logger LOGGER = LoggerFactory.getLogger(CocheService.class);

    @Autowired
    private CocheRepository cocheRepository;

    @Transactional(readOnly = true)
    public List<Coche> findAll() {
        LOGGER.info("Buscando todos los coches");
        return cocheRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Coche> findById(Long id) {
        LOGGER.info(String.format("Buscando coche con Id: %d", id));
        return cocheRepository.findById(id);
    }

    public Coche save(Coche coche) {
        LOGGER.info("Guardando coche");
        return cocheRepository.save(coche);
    }

    public Coche update(Long id, Coche cocheDetails) {
        LOGGER.info(String.format("Actualizando coche con Id: %d", id));
        Optional<Coche> opt = cocheRepository.findById(id);
        if (opt.isEmpty()) {
            return null;
        }
        Coche coche = opt.get();
        coche.setMarca(cocheDetails.getMarca());
        coche.setModelo(cocheDetails.getModelo());
        return cocheRepository.save(coche);
    }

    public void delete(Long id) {
        LOGGER.info(String.format("Eliminando coche con Id: %d", id));
        cocheRepository.deleteById(id);
        
    }
}
