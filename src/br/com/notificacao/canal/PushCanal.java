package br.com.notificacao.canal;

import br.com.notificacao.dominio.Destinatario;
import br.com.notificacao.dominio.Notificacao;
import br.com.notificacao.dominio.ResultadoEnvio;
import br.com.notificacao.dominio.TipoCanal;

/** Envio de push para o aplicativo (serviço de push simulado). */
public class PushCanal extends CanalBase {

    private final String chaveApi;

    public PushCanal(String chaveApi) {
        this.chaveApi = chaveApi;
    }

    @Override
    protected String validarDestinatario(Destinatario d) {
        if (d.tokenDispositivo() == null || d.tokenDispositivo().isBlank()) {
            return "Destinatário sem dispositivo registrado para push";
        }
        return null;
    }

    @Override
    protected ResultadoEnvio chamarProvedor(Notificacao n) {
        System.out.printf("    [PUSH chave=%s...] -> dispositivo %s | \"%s\"%n",
                chaveApi.substring(0, 4), n.getDestinatario().tokenDispositivo(), n.getMensagem().titulo());
        return ResultadoEnvio.ok("Push enfileirado");
    }

    @Override
    public TipoCanal getTipo() { return TipoCanal.PUSH; }
}
