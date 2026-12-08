package br.com.lucas.orcamento.controller;

import br.com.lucas.orcamento.ai.AssistenteService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@RestController
@RequestMapping("/api/assistente")
public class AssistenteController {
    private final ObjectProvider<AssistenteService> assistente;

    public AssistenteController(ObjectProvider<AssistenteService> assistente) {
        this.assistente = assistente;
    }

    public record Comando(@NotBlank @Size(max = 2000) String texto) {}
    public record Resposta(String texto) {}
    public record RespostaVoz(String transcricao, String resposta, String audioBase64, String formato) {}

    private AssistenteService ia() {
        var service = assistente.getIfAvailable();
        if (service == null) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "Ative o perfil ia e configure OPENAI_API_KEY.");
        return service;
    }

    @PostMapping("/texto")
    public Resposta texto(@Valid @RequestBody Comando comando) {
        return new Resposta(ia().interpretar(comando.texto()));
    }

    @PostMapping(value = "/voz", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RespostaVoz voz(@RequestParam("audio") MultipartFile audio) {
        String nome = Optional.ofNullable(audio.getOriginalFilename()).orElse("").toLowerCase(Locale.ROOT);
        if (audio.isEmpty() || !nome.matches(".*\\.(mp3|wav|m4a|flac|ogg|webm|mp4|mpeg|mpga)$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Envie um arquivo de áudio válido.");
        }
        var service = ia();
        String transcricao = service.transcrever(audio.getResource());
        if (transcricao == null || transcricao.isBlank() || transcricao.length() > 2000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Áudio sem comando claro ou muito longo.");
        }
        String resposta = service.interpretar(transcricao);
        byte[] bytes = service.sintetizar(resposta);
        return new RespostaVoz(transcricao, resposta, Base64.getEncoder().encodeToString(bytes), "audio/mpeg");
    }
}
