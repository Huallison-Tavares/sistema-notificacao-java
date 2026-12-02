package br.com.notificacao.dominio;

/**
 * Resposta de uma tentativa de envio.
 * {@code recuperavel} indica se vale a pena tentar de novo
 * (ex.: timeout do provedor) ou não (ex.: telefone inválido).
 */
public record ResultadoEnvio(boolean sucesso, String detalhe, boolean recuperavel) {

    public static ResultadoEnvio ok(String detalhe) {
        return new ResultadoEnvio(true, detalhe, false);
    }

    public static ResultadoEnvio falha(String detalhe, boolean recuperavel) {
        return new ResultadoEnvio(false, detalhe, recuperavel);
    }
}
