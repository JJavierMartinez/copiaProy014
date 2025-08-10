package es.cic.curso25.proy014.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.cic.curso25.proy014.model.Plaza;
import es.cic.curso25.proy014.service.PlazaService;

@RestController
@RequestMapping("/plaza")
public class PlazaController {
    
    @Autowired
    private PlazaService plazaService;
    
    @GetMapping
    public List<Plaza> getAllPlazas() {
        return plazaService.getAllPlazas();
    }
}
