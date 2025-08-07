package es.cic.curso25.proy014.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import es.cic.curso25.proy014.model.Coche;
import es.cic.curso25.proy014.service.CocheService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.Optional;


import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/coche")
public class CocheController {

    private static final Logger LOGGER = LoggerFactory.getLogger(CocheController.class);
    @Autowired
    private CocheService cocheService;

    @PreAuthorize("hasRole('USUARIO')")
    @GetMapping
    public List<Coche> getAllCoches() {
        LOGGER.info("Buscando todos los coches");
        return cocheService.findAll();
    }

    @PreAuthorize("hasRole('USUARIO')")
    @GetMapping("/{id}")
    public Optional<Coche> getCocheById(@PathVariable Long id) {
        LOGGER.info(String.format("Buscando coche con Id: %d", id));
        return cocheService.findById(id);
    }

    @PreAuthorize("hasRole('USUARIO')")
    @PostMapping
    public Coche createCoche(@RequestBody Coche coche) {
        LOGGER.info("Guardando coche");
        return cocheService.save(coche);
    }

    @PreAuthorize("hasRole('USUARIO')")
    @PutMapping("/{id}")
    public Optional<Coche> updateCoche(@PathVariable Long id, @RequestBody Coche cocheDetails) {
        LOGGER.info(String.format("Actualizando coche con Id: %d", id));
        return Optional.ofNullable(cocheService.update(id, cocheDetails));
    }

    @PreAuthorize("hasRole('USUARIO')")
    @DeleteMapping("/{id}")
    public void deleteCoche(@PathVariable Long id) {
        LOGGER.info(String.format("Eliminando coche con Id: %d", id));
        cocheService.delete(id);
    }
}
