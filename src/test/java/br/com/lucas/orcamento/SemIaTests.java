package br.com.lucas.orcamento;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:semia;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class SemIaTests {
    @Autowired MockMvc mvc;

    @Test
    void apiFuncionaSemChaveEAssistenteInformaComoAtivar() throws Exception {
        mvc.perform(get("/api/orcamento/resumo")).andExpect(status().isOk());
        mvc.perform(post("/api/assistente/texto").contentType("application/json")
                        .content("{\"texto\":\"Qual é meu saldo?\"}"))
                .andExpect(status().isServiceUnavailable());
    }
}
