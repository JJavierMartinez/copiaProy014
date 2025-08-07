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
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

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
        Coche cocheRef = new Coche();
        cocheRef.setId(coche.getId());

        Multa multa1 = new Multa();
        multa1.setMonto(100.0);
        multa1.setFecha(LocalDate.now());
        multa1.setCoche(cocheRef);

        Multa multa2 = new Multa();
        multa2.setMonto(200.0);
        multa2.setFecha(LocalDate.now().plusDays(1));
        multa2.setCoche(cocheRef);

        String json1 = objectMapper.writeValueAsString(multa1);
        String json2 = objectMapper.writeValueAsString(multa2);

        mockMvc.perform(post("/multa")
                .with(httpBasic("usuario", "password"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json1))
                .andExpect(status().isOk());

        mockMvc.perform(post("/multa")
                .with(httpBasic("usuario", "password"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json2))
                .andExpect(status().isOk());

        List<Multa> multas = multaRepository.findAll();
        long count = multas.stream()
            .filter(m -> m.getCoche() != null && m.getCoche().getId().equals(coche.getId()))
            .count();
        assertThat(count).isGreaterThanOrEqualTo(2);
    }

        @Test
    void listarTodasLasMultas() throws Exception {
        // Crear y guardar un coche
        Coche cocheRef = new Coche();
        cocheRef.setId(coche.getId());

        // Crear y guardar dos multas
        Multa multa1 = new Multa();
        multa1.setMonto(50.0);
        multa1.setFecha(LocalDate.now());
        multa1.setCoche(cocheRef);

        Multa multa2 = new Multa();
        multa2.setMonto(75.0);
        multa2.setFecha(LocalDate.now().plusDays(1));
        multa2.setCoche(cocheRef);

        multaRepository.save(multa1);
        multaRepository.save(multa2);

        mockMvc.perform(get("/multa").with(httpBasic("usuario", "password")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").exists())
            .andExpect(jsonPath("$[1].id").exists())
            .andExpect(jsonPath("$[0].monto").value(50.0))
            .andExpect(jsonPath("$[1].monto").value(75.0));
    }

        @Test
        void listarMultasPorCoche() throws Exception {
        // Crear y guardar un coche
        Coche cocheRef = new Coche();
        cocheRef.setId(coche.getId());

        // Crear y guardar dos multas para este coche
        Multa multa1 = new Multa();
        multa1.setMonto(30.0);
        multa1.setFecha(LocalDate.now());
        multa1.setCoche(cocheRef);

        Multa multa2 = new Multa();
        multa2.setMonto(60.0);
        multa2.setFecha(LocalDate.now().plusDays(1));
        multa2.setCoche(cocheRef);

        multaRepository.save(multa1);
        multaRepository.save(multa2);

        // Crear una multa para otro coche
        Coche otroCoche = new Coche();
        otroCoche.setMarca("Seat");
        otroCoche.setModelo("Ibiza");
        otroCoche = cocheRepository.save(otroCoche);
        Multa multaOtra = new Multa();
        multaOtra.setMonto(99.0);
        multaOtra.setFecha(LocalDate.now());
        multaOtra.setCoche(otroCoche);
        multaRepository.save(multaOtra);

        mockMvc.perform(get("/multa/coche/" + coche.getId()).with(httpBasic("usuario", "password")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].monto").value(30.0))
            .andExpect(jsonPath("$[1].monto").value(60.0))
            .andExpect(jsonPath("$[2]").doesNotExist());
    }

}
