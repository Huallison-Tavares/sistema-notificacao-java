package br.com.notificacao.dominio;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/** Uma notificação enviada a um destinatário por um canal específico. */
public class Notificacao {

    private final UUID id;
    private final Destinatario destinatario;
    private final Mensagem mensagem;
    private final TipoCanal canal;
    private final LocalDateTime criadaEm;
    private final List<TentativaEnvio> tentativas = new ArrayList<>();
    private StatusNotificacao status;
    private String detalhe;

    public Notificacao(Destinatario destinatario, Mensagem mensagem, TipoCanal canal) {
        this.id = UUID.randomUUID();
        this.destinatario = destinatario;
        this.mensagem = mensagem;
        this.canal = canal;
        this.criadaEm = LocalDateTime.now();
        this.status = StatusNotificacao.PENDENTE;
    }

    /** Registra o resultado de uma tentativa; a notificação continua PENDENTE. */
    public void registrarTentativa(ResultadoEnvio resultado) {
        exigirPendente();
        tentativas.add(new TentativaEnvio(tentativas.size() + 1, LocalDateTime.now(),
                resultado.sucesso(), resultado.detalhe()));
    }

    public void marcarEnviada(String detalhe) {
        exigirPendente();
        this.status = StatusNotificacao.ENVIADA;
        this.detalhe = detalhe;
    }

    public void marcarFalha(String motivo) {
        exigirPendente();
        this.status = StatusNotificacao.FALHOU;
        this.detalhe = motivo;
    }

    /** ENVIADA e FALHOU são estados finais: não voltam para PENDENTE. */
    private void exigirPendente() {
        if (status != StatusNotificacao.PENDENTE) {
            throw new IllegalStateException("Notificação já finalizada: " + status);
        }
    }

    public UUID getId() { return id; }
    public Destinatario getDestinatario() { return destinatario; }
    public Mensagem getMensagem() { return mensagem; }
    public TipoCanal getCanal() { return canal; }
    public LocalDateTime getCriadaEm() { return criadaEm; }
    public StatusNotificacao getStatus() { return status; }
    public String getDetalhe() { return detalhe; }
    public List<TentativaEnvio> getTentativas() { return Collections.unmodifiableList(tentativas); }
    public int getQuantidadeTentativas() { return tentativas.size(); }
}
