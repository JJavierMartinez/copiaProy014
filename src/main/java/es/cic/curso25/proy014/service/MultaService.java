package es.cic.curso25.proy014.service;

import es.cic.curso25.proy014.model.Multa;
import es.cic.curso25.proy014.repository.MultaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class MultaService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MultaService.class);

    @Autowired
    private MultaRepository multaRepository;

    @Transactional(readOnly = true)
    public List<Multa> findAll() {
        LOGGER.info("Buscando todas las multas");
        return multaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Multa> findById(Long id) {
        LOGGER.info("Buscando multa con Id: {}", id);
        return multaRepository.findById(id);
    }

    public Multa save(Multa multa) {
        LOGGER.info("Guardando multa: {}", multa);
        return multaRepository.save(multa);
    }

    public Multa update(Long id, Multa multaDetails) {
        LOGGER.info("Actualizando multa con Id: {}", id);
        Optional<Multa> opt = multaRepository.findById(id);
        if (opt.isEmpty()) {
            LOGGER.warn("No se encontró multa con Id: {} para actualizar", id);
            return null;
        }
        Multa multa = opt.get();
        multa.setMonto(multaDetails.getMonto());
        multa.setFecha(multaDetails.getFecha());
        multa.setCoche(multaDetails.getCoche());
        return multaRepository.save(multa);
    }

    public boolean delete(Long id) {
        LOGGER.info("Eliminando multa con Id: {}", id);
        if (!multaRepository.existsById(id)) {
            LOGGER.warn("No se encontró multa con Id: {} para eliminar", id);
            return false;
        }
        multaRepository.deleteById(id);
        return true;
    }
}
