package es.cic.curso25.proy014.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import es.cic.curso25.proy014.model.Coche;
import es.cic.curso25.proy014.model.Multa;
import es.cic.curso25.proy014.repository.CocheRepository;
import es.cic.curso25.proy014.repository.MultaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class MultaControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CocheRepository cocheRepository;

    @Autowired
    private MultaRepository multaRepository;

    private Coche coche;

    @BeforeEach
    void setUp() {
        multaRepository.deleteAll();
        cocheRepository.deleteAll();

        // Crear coche y plaza como en el antiguo data.sql
        Coche c = new Coche();
        c.setMarca("Ford");
        c.setModelo("Focus");
        coche = cocheRepository.save(c);
    }

    @Test
    void ponerDosMultasAlCocheExistente() throws Exception {
        Multa multa1 = new Multa();
        multa1.setMonto(100.0);
        multa1.setFecha(LocalDate.now());
        multa1.setCoche(coche);

        Multa multa2 = new Multa();
        multa2.setMonto(200.0);
        multa2.setFecha(LocalDate.now().plusDays(1));
        multa2.setCoche(coche);

        String json1 = objectMapper.writeValueAsString(multa1);
        String json2 = objectMapper.writeValueAsString(multa2);

        mockMvc.perform(post("/multa")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json1))
                .andExpect(status().isOk());

        mockMvc.perform(post("/multa")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json2))
                .andExpect(status().isOk());

        List<Multa> multas = multaRepository.findAll();
        long count = multas.stream().filter(m -> m.getCoche().getId().equals(coche.getId())).count();
        assertThat(count).isGreaterThanOrEqualTo(2);
    }
}
