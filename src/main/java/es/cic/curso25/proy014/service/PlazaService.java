package es.cic.curso25.proy014.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import es.cic.curso25.proy014.model.Plaza;
import es.cic.curso25.proy014.repository.PlazaRepository;

@Service
public class PlazaService {

    @Autowired
    private PlazaRepository plazaRepository;

    public List<Plaza> getAllPlazas() {
        return plazaRepository.findAll(); 
    }
}
