package br.com.notificacao.canal;

import br.com.notificacao.dominio.Destinatario;
import br.com.notificacao.dominio.Notificacao;
import br.com.notificacao.dominio.ResultadoEnvio;

/**
 * Passos comuns a todo canal: validar o destinatário, só então chamar o
 * provedor externo (simulado) e registrar a tentativa na notificação.
 */
public abstract class CanalBase implements CanalNotificacao {

    @Override
    public final ResultadoEnvio enviar(Notificacao notificacao) {
        String erro = validarDestinatario(notificacao.getDestinatario());
        ResultadoEnvio resultado = (erro != null)
                ? ResultadoEnvio.falha(erro, false) // dado inválido: não adianta repetir
                : chamarProvedor(notificacao);
        notificacao.registrarTentativa(resultado);
        return resultado;
    }

    /** @return mensagem de erro, ou {@code null} se o destinatário é válido. */
    protected abstract String validarDestinatario(Destinatario destinatario);

    protected abstract ResultadoEnvio chamarProvedor(Notificacao notificacao);
}
