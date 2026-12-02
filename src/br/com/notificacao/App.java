package br.com.notificacao;

import br.com.notificacao.dominio.Destinatario;
import br.com.notificacao.dominio.Mensagem;
import br.com.notificacao.dominio.TipoCanal;
import br.com.notificacao.fabrica.FabricaEmail;
import br.com.notificacao.fabrica.FabricaPush;
import br.com.notificacao.fabrica.FabricaSms;
import br.com.notificacao.observador.HistoricoEnvios;
import br.com.notificacao.observador.MetricasEnvio;
import br.com.notificacao.servico.NotificacaoService;

import java.nio.charset.Charset;
import java.util.EnumSet;
import java.util.Scanner;

/**
 * Ponto de entrada da prova de conceito. Ao rodar, mostra um menu:
 * enviar uma notificação digitando os dados, ou rodar a demonstração automática.
 * Com o argumento {@code demo}, roda direto a demonstração (sem menu).
 */
public class App {

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("demo")) {
            demonstracao();
            return;
        }
        Scanner entrada = entradaDoTerminal();
        while (true) {
            System.out.println();
            System.out.println("=== Sistema de Notificação ===");
            System.out.println("1 - Enviar notificação (você digita destinatário, canais e mensagem)");
            System.out.println("2 - Rodar a demonstração automática (cenários Ana e Bruno)");
            System.out.println("0 - Sair");
            System.out.print("Opção: ");
            if (!entrada.hasNextLine()) {
                return;
            }
            switch (entrada.nextLine().trim()) {
                case "1" -> new ModoInterativo(entrada).executar();
                case "2" -> demonstracao();
                case "0" -> { return; }
                default -> System.out.println("Opção inválida.");
            }
        }
    }

    /**
     * Lê o teclado na mesma codificação que o Java usa para escrever no terminal
     * (no Windows, a página de código do console), para os acentos baterem nos dois sentidos.
     */
    static Scanner entradaDoTerminal() {
        return new Scanner(System.in, Charset.forName(System.getProperty("stdout.encoding", Charset.defaultCharset().name())));
    }

    /** Demonstração automática dos três padrões, com dados fixos. */
    static void demonstracao() {
        // 1) Configuração: cada fábrica sabe criar o seu canal (Factory Method)
        //    e já diz quais comportamentos extras ele recebe (Decorator).
        NotificacaoService servico = new NotificacaoService();
        servico.registrarFabrica(new FabricaEmail("smtp.exemplo.com", "nao-responda@exemplo.com").comLog());
        servico.registrarFabrica(new FabricaSms("+5511900000000", 1).comRetry(3).comLog());
        servico.registrarFabrica(new FabricaPush("AIzaChaveDeTeste").comLog());

        // 2) Observadores interessados nos resultados (Observer).
        HistoricoEnvios historico = new HistoricoEnvios();
        MetricasEnvio metricas = new MetricasEnvio();
        servico.adicionarObservador(historico);
        servico.adicionarObservador(metricas);

        Mensagem pedidoEnviado = new Mensagem("Pedido #1042 enviado",
                "Seu pedido saiu para entrega e chega em até 3 dias úteis.");

        // Cenário 1: três canais; o gateway de SMS dá timeout uma vez e o retry resolve.
        Destinatario ana = new Destinatario("Ana", "ana@exemplo.com", "+5511988887777", "tok-ana-123",
                EnumSet.of(TipoCanal.EMAIL, TipoCanal.SMS, TipoCanal.PUSH));
        titulo("Cenário 1 - Ana (E-mail + SMS + Push, SMS instável)");
        servico.enviar(ana, pedidoEnviado);

        // Cenário 2: dados inválidos geram falha não recuperável (sem retry).
        Destinatario bruno = new Destinatario("Bruno", "bruno@exemplo.com", "11-9999", null,
                EnumSet.of(TipoCanal.EMAIL, TipoCanal.SMS, TipoCanal.PUSH));
        titulo("Cenário 2 - Bruno (telefone inválido, sem app instalado)");
        servico.enviar(bruno, pedidoEnviado);

        titulo("Resultado");
        historico.imprimir();
        System.out.println();
        metricas.imprimirResumo();
    }

    private static void titulo(String texto) {
        System.out.println();
        System.out.println("== " + texto + " ==");
    }
}
