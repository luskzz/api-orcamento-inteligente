package br.com.lucas.orcamento.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiAudioSpeechModel;
import org.springframework.ai.openai.OpenAiAudioTranscriptionModel;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.core.io.Resource;
import org.springframework.util.StringUtils;

@Service
@Profile("ia")
public class AssistenteService {
    private final ChatClient chat;
    private final OrcamentoTools tools;
    private final OpenAiAudioTranscriptionModel transcricao;
    private final OpenAiAudioSpeechModel voz;

    public AssistenteService(ChatClient.Builder builder, OrcamentoTools tools,
                             OpenAiAudioTranscriptionModel transcricao, OpenAiAudioSpeechModel voz) {
        this.chat = builder.build();
        this.tools = tools;
        this.transcricao = transcricao;
        this.voz = voz;
    }

    public String interpretar(String comando) {
        String resposta = chat.prompt()
                .system("""
                        Você é um assistente de orçamento pessoal. Responda em português do Brasil,
                        de forma curta e natural. Use as ferramentas para consultar dados reais.
                        Registre lançamentos somente quando solicitados explicitamente e se tipo,
                        descrição e valor positivo estiverem claros. Se houver dúvida, peça esclarecimento.
                        Não invente valores, não confirme operações sem sucesso da ferramenta.
                        Não faça transferências bancárias nem recomende investimentos.
                        """)
                .user(comando)
                .tools(tools)
                .call().content();
        if (!StringUtils.hasText(resposta)) throw new IllegalStateException("Resposta vazia da IA.");
        return resposta;
    }

    public String transcrever(Resource audio) {
        var prompt = new org.springframework.ai.audio.transcription.AudioTranscriptionPrompt(audio);
        return transcricao.call(prompt).getResult().getOutput();
    }

    public byte[] sintetizar(String resposta) {
        return voz.call(resposta);
    }
}
