package br.com.lucas.orcamento;

import br.com.lucas.orcamento.repository.LancamentoRepository;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:integracaoia;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.ai.openai.api-key=chave-ficticia",
        "spring.ai.retry.max-attempts=1"
})
@ActiveProfiles("ia")
@AutoConfigureMockMvc
class IntegracaoSpringAiTests {
    @Autowired MockMvc mvc;
    @Autowired LancamentoRepository repository;
    static final AtomicInteger chamadas = new AtomicInteger();
    static final HttpServer servidor = criarServidor();

    @DynamicPropertySource
    static void propriedades(DynamicPropertyRegistry registro) {
        registro.add("spring.ai.openai.base-url",
                () -> "http://127.0.0.1:" + servidor.getAddress().getPort());
    }

    @AfterAll
    static void desligar() {
        servidor.stop(0);
    }

    @Test
    void transcricaoToolCallingPersistenciaESintese() throws Exception {
        mvc.perform(multipart("/api/assistente/voz").file(
                        new MockMultipartFile("audio", "comando.wav", "audio/wav", new byte[]{1, 2})))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transcricao").value("Registre 30 reais de almoço"))
                .andExpect(jsonPath("$.resposta").value("Despesa registrada."))
                .andExpect(jsonPath("$.audioBase64").value("AQID"));
        assertEquals(1, repository.count());
        assertEquals(2, chamadas.get());
        assertEquals("Almoço", repository.findAll().get(0).getDescricao());
    }

    private static HttpServer criarServidor() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/v1/audio/transcriptions", exchange ->
                    responder(exchange, "text/plain",
                            "Registre 30 reais de almoço".getBytes(StandardCharsets.UTF_8)));
            server.createContext("/v1/audio/speech", exchange ->
                    responder(exchange, "audio/mpeg", new byte[]{1, 2, 3}));
            server.createContext("/v1/chat/completions", exchange -> {
                String body;
                if (chamadas.incrementAndGet() == 1) {
                    body = """
                            {"id":"chat-1","object":"chat.completion","created":1700000000,"model":"gpt-4o-mini","choices":[{"index":0,"message":{"role":"assistant","content":null,"tool_calls":[{"id":"call_1","type":"function","function":{"name":"registrar","arguments":"{\\"tipo\\":\\"DESPESA\\",\\"descricao\\":\\"Almoço\\",\\"valor\\":30.00}"}}]},"finish_reason":"tool_calls"}],"usage":{"prompt_tokens":20,"completion_tokens":20,"total_tokens":40}}
                            """;
                } else {
                    body = """
                            {"id":"chat-2","object":"chat.completion","created":1700000001,"model":"gpt-4o-mini","choices":[{"index":0,"message":{"role":"assistant","content":"Despesa registrada."},"finish_reason":"stop"}],"usage":{"prompt_tokens":20,"completion_tokens":10,"total_tokens":30}}
                            """;
                }
                responder(exchange, "application/json", body.getBytes(StandardCharsets.UTF_8));
            });
            server.start();
            return server;
        } catch (IOException erro) {
            throw new IllegalStateException(erro);
        }
    }

    private static void responder(HttpExchange exchange, String tipo, byte[] bytes) throws IOException {
        try (exchange) {
            exchange.getRequestBody().readAllBytes();
            exchange.getResponseHeaders().set("Content-Type", tipo);
            exchange.sendResponseHeaders(200, bytes.length);
            exchange.getResponseBody().write(bytes);
        }
    }
}
