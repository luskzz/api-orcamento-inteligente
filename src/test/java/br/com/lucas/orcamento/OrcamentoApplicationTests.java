package br.com.lucas.orcamento;

import br.com.lucas.orcamento.ai.AssistenteService;
import br.com.lucas.orcamento.ai.OrcamentoTools;
import br.com.lucas.orcamento.model.TipoLancamento;
import br.com.lucas.orcamento.repository.LancamentoRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:teste;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class OrcamentoApplicationTests {

    @Autowired MockMvc mvc;
    @Autowired LancamentoRepository repository;
    @Autowired OrcamentoTools tools;
    @MockitoBean AssistenteService assistente;

    @BeforeEach
    void limparBanco() {
        repository.deleteAll();
    }

    @Test
    void registraReceitaEDespesaECalculaSaldo() throws Exception {
        mvc.perform(post("/api/orcamento/lancamentos")
                        .contentType("application/json")
                        .content("""
                                {"tipo":"RECEITA","descricao":"Salário","valor":2500.00}
                                """))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/orcamento/lancamentos")
                        .contentType("application/json")
                        .content("""
                                {"tipo":"DESPESA","descricao":"Mercado","valor":150.50}
                                """))
                .andExpect(status().isCreated());

        mvc.perform(get("/api/orcamento/resumo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.receitas").value(2500))
                .andExpect(jsonPath("$.despesas").value(150.50))
                .andExpect(jsonPath("$.saldo").value(2349.50));
        mvc.perform(get("/api/orcamento/lancamentos"))
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void rejeitaValorInvalido() throws Exception {
        mvc.perform(post("/api/orcamento/lancamentos")
                        .contentType("application/json")
                        .content("""
                                {"tipo":"DESPESA","descricao":"Mercado","valor":-10}
                                """))
                .andExpect(status().isBadRequest());
        assertEquals(0, repository.count());
    }

    @Test
    void ferramentaIAExecutaRegraReal() {
        var lancamento = tools.registrar(TipoLancamento.DESPESA, "Transporte", new BigDecimal("12.50"));
        assertNotNull(lancamento.getId());
        assertEquals(1, repository.count());
        assertEquals(new BigDecimal("-12.50"), tools.consultarResumo().saldo());
    }

    @Test
    void recebeComandoDeTexto() throws Exception {
        when(assistente.interpretar("Qual é meu saldo?")).thenReturn("Seu saldo é zero.");
        mvc.perform(post("/api/assistente/texto")
                        .contentType("application/json")
                        .content("""
                                {"texto":"Qual é meu saldo?"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.texto").value("Seu saldo é zero."));
    }

    @Test
    void fluxoDeVozSimulado() throws Exception {
        when(assistente.transcrever(any(Resource.class))).thenReturn("Registre 30 reais de almoço");
        when(assistente.interpretar("Registre 30 reais de almoço")).thenAnswer(invocation -> {
            tools.registrar(TipoLancamento.DESPESA, "Almoço", new BigDecimal("30.00"));
            return "Despesa registrada.";
        });
        when(assistente.sintetizar("Despesa registrada.")).thenReturn(new byte[]{1, 2, 3});

        mvc.perform(multipart("/api/assistente/voz").file(
                        new MockMultipartFile("audio", "comando.mp3", "audio/mpeg", new byte[]{1})))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transcricao").value("Registre 30 reais de almoço"))
                .andExpect(jsonPath("$.resposta").value("Despesa registrada."))
                .andExpect(jsonPath("$.audioBase64").value("AQID"))
                .andExpect(jsonPath("$.formato").value("audio/mpeg"));
        assertEquals(new BigDecimal("-30.00"), tools.consultarResumo().saldo());
    }

    @Test
    void rejeitaArquivoInvalido() throws Exception {
        mvc.perform(multipart("/api/assistente/voz").file(
                        new MockMultipartFile("audio", "texto.txt", "text/plain", new byte[]{1})))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(assistente);
    }
}
