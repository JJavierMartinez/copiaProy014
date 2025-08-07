package es.cic.curso25.proy014.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import es.cic.curso25.proy014.model.Multa;
import es.cic.curso25.proy014.service.MultaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/multa")
public class MultaController {

    private static final Logger LOGGER = LoggerFactory.getLogger(MultaController.class);

    @Autowired
    private MultaService multaService;

    @PreAuthorize("hasRole('USUARIO')")
    @GetMapping("/coche/{cocheId}")
    public List<Multa> getMultasByCoche(@PathVariable Long cocheId) {
        LOGGER.info("Buscando multas por id de coche: {}", cocheId);
        return multaService.findByCocheId(cocheId);
    }

    @PreAuthorize("hasRole('USUARIO')")
    @GetMapping
    public List<Multa> getAllMultas() {
        LOGGER.info("Buscando todas las multas");
        return multaService.findAll();
    }

    @PreAuthorize("hasRole('USUARIO')")
    @GetMapping("/{id}")
    public Optional<Multa> getMultaById(@PathVariable Long id) {
        LOGGER.info("Buscando multa con Id: {}", id);
        return multaService.findById(id);
    }

    @PreAuthorize("hasRole('USUARIO')")
    @PostMapping
    public Multa createMulta(@RequestBody Multa multa) {
        LOGGER.info("Guardando multa");
        return multaService.save(multa);
    }

    @PreAuthorize("hasRole('USUARIO')")
    @PutMapping("/{id}")
    public Optional<Multa> updateMulta(@PathVariable Long id, @RequestBody Multa multaDetails) {
        LOGGER.info("Actualizando multa con Id: {}", id);
        return Optional.ofNullable(multaService.update(id, multaDetails));
    }

    @PreAuthorize("hasRole('USUARIO')")
    @DeleteMapping("/{id}")
    public void deleteMulta(@PathVariable Long id) {
        LOGGER.info("Eliminando multa con Id: {}", id);
        multaService.delete(id);
    }
}
