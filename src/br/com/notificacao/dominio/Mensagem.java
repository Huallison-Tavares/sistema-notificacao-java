package br.com.notificacao.dominio;

/** Conteúdo da notificação, independente do canal. */
public record Mensagem(String titulo, String corpo) {
}
