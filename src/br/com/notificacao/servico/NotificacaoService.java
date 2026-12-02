package br.com.notificacao.servico;

import br.com.notificacao.dominio.Destinatario;
import br.com.notificacao.dominio.Mensagem;
import br.com.notificacao.dominio.Notificacao;
import br.com.notificacao.dominio.ResultadoEnvio;
import br.com.notificacao.dominio.TipoCanal;
import br.com.notificacao.fabrica.FabricaCanal;
import br.com.notificacao.observador.ObservadorEnvio;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Ponto de entrada do módulo. Cliente do Factory Method (pede canais às
 * fábricas) e Sujeito do Observer (avisa os observadores de cada resultado).
 * Não conhece nenhuma classe concreta de canal.
 */
public class NotificacaoService {

    private final Map<TipoCanal, FabricaCanal> fabricas = new EnumMap<>(TipoCanal.class);
    private final List<ObservadorEnvio> observadores = new ArrayList<>();

    public void registrarFabrica(FabricaCanal fabrica) {
        fabricas.put(fabrica.getTipo(), fabrica);
    }

    public void adicionarObservador(ObservadorEnvio observador) {
        observadores.add(observador);
    }

    public void removerObservador(ObservadorEnvio observador) {
        observadores.remove(observador);
    }

    /** Envia a mensagem por todos os canais preferidos do destinatário. */
    public List<Notificacao> enviar(Destinatario destinatario, Mensagem mensagem) {
        List<Notificacao> enviadas = new ArrayList<>();
        for (TipoCanal tipo : destinatario.canaisPreferidos()) {
            Notificacao notificacao = new Notificacao(destinatario, mensagem, tipo);
            ResultadoEnvio resultado = enviarPorCanal(tipo, notificacao);
            if (resultado.sucesso()) {
                notificacao.marcarEnviada(resultado.detalhe());
            } else {
                notificacao.marcarFalha(resultado.detalhe());
            }
            notificarObservadores(notificacao, resultado);
            enviadas.add(notificacao);
        }
        return enviadas;
    }

    private ResultadoEnvio enviarPorCanal(TipoCanal tipo, Notificacao notificacao) {
        FabricaCanal fabrica = fabricas.get(tipo);
        if (fabrica == null) {
            return ResultadoEnvio.falha("Canal " + tipo + " não configurado", false);
        }
        return fabrica.obterCanal().enviar(notificacao);
    }

    private void notificarObservadores(Notificacao notificacao, ResultadoEnvio resultado) {
        for (ObservadorEnvio observador : observadores) {
            observador.aoConcluirEnvio(notificacao, resultado);
        }
    }
}
