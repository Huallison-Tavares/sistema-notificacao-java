# Sistema de Notificação — UML e Padrões de Projeto

Trabalho prático individual da disciplina **Análise e Projeto de Sistemas I**
(Centro Universitário Católica de Quixadá — prof. Wagner Luiz Braga Bezerra).
Aluno: Huallison Leite Tavares.

Projeto da arquitetura de um módulo de notificações
(E-mail, SMS e Push) com diagramas UML e padrões de projeto, mais uma prova
de conceito em Java (console).

A documentação completa (definição do problema, diagramas, justificativa dos
padrões e explicação do código) é entregue em PDF pelo AVA.

## Padrões aplicados

| Categoria | Padrão | Onde |
|---|---|---|
| Criacional | **Factory Method** (padrão da prova de conceito) | `fabrica/FabricaCanal` + `FabricaEmail`, `FabricaSms`, `FabricaPush` |
| Estrutural | Decorator | `decorador/CanalDecorator`, `RetryDecorator`, `LogDecorator` |
| Comportamental | Observer | `observador/ObservadorEnvio`, `HistoricoEnvios`, `MetricasEnvio` |

## Como executar

Requer JDK 17 ou mais novo.

```sh
# Linux / macOS / Git Bash
sh executar.sh     # abre o menu (enviar notificação / demonstração)
sh testar.sh       # testes

# Windows (cmd / PowerShell)
executar.bat       # no PowerShell: .\executar.bat
testar.bat         # no PowerShell: .\testar.bat
```

### O que o programa faz

Ao rodar `App` (pelos scripts acima ou pelo botão **Run** do VS Code em
`App.java`), aparece um menu:

- **1** — enviar uma notificação: você digita destinatário, canais e mensagem, e
  o programa responde na hora se cada canal enviou ou falhou (e por quê);
- **2** — demonstração automática (cenários fixos Ana e Bruno);
- **0** — sair.

Os provedores são simulados: nada é enviado de verdade, mas validação, retry,
log, histórico e métricas funcionam. `java -cp out br.com.notificacao.App demo`
roda direto a demonstração, sem menu.

## Estrutura

```
src/br/com/notificacao/
├── App.java                 menu + demonstração automática
├── ModoInterativo.java      envio de notificação digitando os dados
├── dominio/                 Notificacao, Destinatario, Mensagem, ResultadoEnvio, enums
├── canal/                   CanalNotificacao, CanalBase, EmailCanal, SmsCanal, PushCanal
├── fabrica/                 Factory Method
├── decorador/               Decorator
├── observador/              Observer
└── servico/                 NotificacaoService
test/br/com/notificacao/     TestesPadroes (sem framework)
```
