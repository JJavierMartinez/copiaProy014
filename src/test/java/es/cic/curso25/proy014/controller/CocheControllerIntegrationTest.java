package es.cic.curso25.proy014.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import es.cic.curso25.proy014.model.Coche;
import es.cic.curso25.proy014.model.Multa;
import es.cic.curso25.proy014.model.Plaza;
import es.cic.curso25.proy014.repository.CocheRepository;
import es.cic.curso25.proy014.repository.PlazaRepository;
import es.cic.curso25.proy014.repository.MultaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

import java.time.LocalDate;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class CocheControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PlazaRepository plazaRepository;

    @Autowired
    private CocheRepository cocheRepository;

    private Plaza plazaLibre;

    @Autowired
    private MultaRepository multaRepository;

    @BeforeEach
    void setUp() {
        // Limpiar datos previos
        cocheRepository.deleteAll();
        plazaRepository.deleteAll();

        // Crear plazas como en el antiguo data.sql
        Plaza p1 = new Plaza();
        p1.setUbicacion("A1");
        plazaRepository.save(p1);
        Plaza p2 = new Plaza();
        p2.setUbicacion("A2");
        plazaRepository.save(p2);
        Plaza p3 = new Plaza();
        p3.setUbicacion("B1");
        plazaRepository.save(p3);
        Plaza p4 = new Plaza();
        p4.setUbicacion("B2");
        plazaRepository.save(p4);
        Plaza p5 = new Plaza();
        p5.setUbicacion("C1");
        plazaRepository.save(p5);

        // Tomamos la primera plaza libre
        plazaLibre = p1;
    }

    @Test
    void obtenerCochePorId() throws Exception {
        // Crear y guardar un coche con plaza
        Coche coche = new Coche();
        coche.setMarca("Renault");
        coche.setModelo("Clio");
        coche.setPlaza(plazaLibre);
        coche = cocheRepository.save(coche);

        mockMvc.perform(get("/coche/" + coche.getId())
                .with(httpBasic("usuario", "password")))
        .andDo(print())
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(coche.getId()))
        .andExpect(jsonPath("$.marca").value("Renault"))
        .andExpect(jsonPath("$.modelo").value("Clio"))
        .andExpect(jsonPath("$.plaza.id").value(plazaLibre.getId()));
    }

    @Test
    void actualizarCocheYPlaza() throws Exception {
        // Crear y guardar un coche con plaza
        Coche coche = new Coche();
        coche.setMarca("Seat");
        coche.setModelo("Ibiza");
        coche.setPlaza(plazaLibre);
        coche = cocheRepository.save(coche);

        // Cambiar datos y plaza
        Plaza nuevaPlaza = plazaRepository.findAll().stream().filter(p -> !p.getId().equals(plazaLibre.getId())).findFirst().orElseThrow();
        coche.setMarca("Seat");
        coche.setModelo("Leon");
        coche.setPlaza(nuevaPlaza);

        String json = objectMapper.writeValueAsString(coche);

        mockMvc.perform(put("/coche/" + coche.getId())
                .with(httpBasic("usuario", "password"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(coche.getId()))
                .andExpect(jsonPath("$.modelo").value("Leon"))
                .andExpect(jsonPath("$.plaza.id").value(nuevaPlaza.getId()));

        Coche actualizado = cocheRepository.findById(coche.getId()).orElse(null);
        assertThat(actualizado).isNotNull();
        assertThat(actualizado.getModelo()).isEqualTo("Leon");
        assertThat(actualizado.getPlaza().getId()).isEqualTo(nuevaPlaza.getId());
    }

    @Test
    void borrarCocheConPlazaYMultas() throws Exception {
        // Crear y guardar un coche con plaza
        Coche coche = new Coche();
        coche.setMarca("VW");
        coche.setModelo("Golf");
        coche.setPlaza(plazaLibre);
        coche = cocheRepository.save(coche);

        // Añadir una multa
        Multa multa = new Multa();
        multa.setMonto(50.0);
        multa.setFecha(LocalDate.now());
        multa.setCoche(coche);
        coche.getMultas().add(multa);
        cocheRepository.save(coche);

        // Guardar el id antes de borrar
        final Long cocheId = coche.getId();

        // Borrar el coche
        mockMvc.perform(delete("/coche/" + cocheId)
                .with(httpBasic("usuario", "password")))
                .andDo(print())
                .andExpect(status().isOk());

        assertThat(cocheRepository.findById(cocheId)).isEmpty();
        // La plaza debe seguir existiendo y no tener coche asignado
        Plaza plaza = plazaRepository.findById(plazaLibre.getId()).orElse(null);
        assertThat(plaza).isNotNull();
        assertThat(plaza.getCoche()).isNull();
        // Las multas deben ser eliminadas por cascade
        assertThat(multaRepository.findAll().stream().noneMatch(m -> m.getCoche() != null && m.getCoche().getId().equals(cocheId))).isTrue();
    }

    @Test
    void crearCocheYRelacionarConPlaza() throws Exception {
        Coche coche = new Coche();
        coche.setMarca("Toyota");
        coche.setModelo("Corolla");
        coche.setPlaza(plazaLibre);

        String json = objectMapper.writeValueAsString(coche);

        mockMvc.perform(post("/coche")
                .with(httpBasic("usuario", "password"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andDo(print())
                .andExpect(status().isOk());

        // Verificamos que el coche se ha guardado y está relacionado con la plaza
        Coche cocheGuardado = cocheRepository.findAll().stream()
                .filter(c -> "Toyota".equals(c.getMarca()) && "Corolla".equals(c.getModelo()))
                .findFirst().orElse(null);
        assertThat(cocheGuardado).isNotNull();
        assertThat(cocheGuardado.getPlaza()).isNotNull();
        assertThat(cocheGuardado.getPlaza().getId()).isEqualTo(plazaLibre.getId());
    }
}
