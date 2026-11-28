# OtimizadorDroid

![Demonstração do OtimizadorDroid](docs/demo.png)

App Android nativo (Kotlin + Jetpack Compose) que otimiza o desempenho dos seus apps
recompilando-os via ART (`pm compile`), usando o **Shizuku** para permissões
privilegiadas sem precisar de root no aparelho. Você escolhe quais apps otimizar, com
qual intensidade, e pode deixar tudo rodando sozinho em horários programados. Todo o
estado fica salvo localmente (Room/SQLite) — sem servidor, sem coleta de dados.

## ⚡ Otimização

- **Rápida** (`speed-profile`) — modo padrão do ART, guiado pelo uso real do app.
- **Completa** (`speed`) — recompilação AOT completa e agressiva.
- **Extrema** (`everything`) — o filtro mais agressivo do ART, recompila literalmente
  tudo, sem exceções, para o máximo de desempenho possível.

## 🚀 Modo Desempenho

Ajustes avançados de sistema, tudo via Shizuku (sem root):

- **Renderização Gráfica** — alterna o backend gráfico (HWUI) entre automático,
  OpenGL e Vulkan, com botão **Testar** que lê `getprop debug.hwui.renderer`.
- **Taxa de Atualização** — limita a tela a 60Hz para economizar bateria ou eleva ao
  máximo suportado pelo aparelho para a maior suavidade.
- **Modo API Gráfica** por aplicativo (padrão, nativo, ANGLE, Vulkan).
- **Limpar Memória** — lista os apps seus abertos em segundo plano e fecha/força a parada de todos.
- **Limpar Cache** — apaga o cache de todos os apps de uma vez e mostra o espaço liberado.
- **Atalhos no Quick Settings** — segure *Renderização Gráfica* ou *Limpar Memória* para adicionar o atalho ao painel.
- **Modo de emergência** — ao reiniciar o celular, renderização e API gráfica voltam ao normal.

## 🧹 Desinstalar Apps do Sistema

Remove bloatware pré-instalado, com cada app colorido por nível de risco —
**Recomendado**, **Avançado**, **Cuidado** e **Arriscado** — e uma trava de
confirmação extra para a categoria Arriscado. Tudo que for removido fica guardado em
**Restaurar backup** para restaurar com um toque a qualquer momento. A classificação dos
apps usa as listas públicas do UAD-ng e do App Manager, a mesma base do Canta.

## 🔄 Atualização

Em Configurações > Atualização o app consulta o último release do GitHub, baixa o APK e
instala (silencioso com o Shizuku ativo). Pode atualizar sozinho ao abrir o app.

## 📐 DPI

Muda a densidade da tela do celular todo ou por app, com contagem regressiva para voltar
se a tela ficar ilegível.

## 🐕 Modo cão do Shizuku

Nas configurações, vigia a conexão com o Shizuku e a refaz sozinho quando cair.

## 📅 Agendamento automático

- Crie grupos de apps com o nome que você quiser e programe horários exatos (hora,
  minuto e até segundos) para eles se otimizarem sozinhos, mesmo com o app fechado.
- Roda via alarme exato (`AlarmManager`), não depende do app estar aberto.
- Histórico de execuções mostrando o que rodou, quando, e se deu tudo certo.

## 🚫 Apps Restritos

Exclua apps específicos da otimização, individualmente ou em lote, com um gesto de
arrastar.

## 💡 Manter tela ligada durante a otimização

Recurso opcional para aparelhos que travam a otimização quando a tela bloqueia
sozinha. O aparelho nunca dorme profundamente enquanto otimiza; depois de um tempo
que você escolhe, a tela escurece para economizar bateria, e volta ao tocar nela.

## 🌍 10 idiomas

Português (Brasil e Portugal), Inglês, Espanhol, Romeno, Francês, Chinês, Japonês,
Coreano e Hindi.

## 🐛 Log de depuração

Log exportável com as ações do app e informações do aparelho (marca, modelo, versão
do Android), útil para diagnosticar problemas específicos de um dispositivo.

## 🎨 Interface

Design "Liquid Glass" com opacidade ajustável, tema claro/escuro.

## 📱 Compatibilidade

- Android 8.0 (API 26) ou superior.
- Compatível com **Shizuku**, **Shizuku+** (Drop-In ou padrão) e **Shevery**.

## ⚠️ Aviso para usuários Xiaomi / MIUI / HyperOS

Se ao tentar iniciar o Shizuku aparecer uma mensagem dizendo que o fabricante do
celular impõe restrições ao uso dele, **isso não é um bug do OtimizadorDroid** — é uma
limitação conhecida da própria Xiaomi, documentada pela comunidade do Shizuku. A
Xiaomi bloqueia certas permissões privilegiadas via ADB por padrão. Para resolver:

1. Em *Configurações > Sobre o telefone*, toque 7 vezes em "Versão da MIUI" (ou
   "Versão do HyperOS") para ativar as Opções de Desenvolvedor, se ainda não
   estiverem ativas.
2. Em *Opções de Desenvolvedor*, ative **"Depuração USB (Configurações de
   segurança)"** — não confundir com a "Depuração USB" comum, é uma opção separada.
3. Essa opção geralmente exige estar logado em uma conta Mi no aparelho, e em alguns
   casos pode levar até 7 dias para ser liberada pela própria Xiaomi (varia por região
   e versão do sistema).
4. Depois de ativada, tente iniciar o Shizuku novamente.

Testado e confirmado no Xiaomi POCO X6 Pro por um usuário da comunidade — o mesmo
princípio deve valer para outros aparelhos Xiaomi/Redmi/POCO com MIUI ou HyperOS.

Outra limitação conhecida: se você ativa o Shizuku por **depuração sem fio** (em vez
de root ou cabo USB), a conexão pode cair quando o celular entra em sono profundo com
a tela apagada — isso é uma limitação do próprio Shizuku/Android, fora do controle
deste app. O OtimizadorDroid avisa você com uma notificação quando um agendamento
falha por esse motivo, e tenta de novo automaticamente. Com root ou cabo USB
conectado, esse problema não acontece.

## 🔒 Privacidade

Sem servidor, sem coleta de dados, sem anúncios, sem SDKs de analytics. A internet é usada
apenas para procurar e baixar atualizações no GitHub. Veja o texto
completo da Política de Privacidade dentro do próprio app (Configurações > Sobre >
Política de Privacidade).

## 🙏 Créditos

Este app depende do [Shizuku](https://github.com/RikkaApps/Shizuku), criado por
[RikkaW](https://github.com/RikkaW) e mantido pela [RikkaApps](https://github.com/RikkaApps),
e é compatível com os forks [Shizuku+](https://github.com/thejaustin/ShizukuPlus) e
[Shevery](https://github.com/HmnDev-Tech/shevery). É o Shizuku (ou um de seus forks
compatíveis) que permite ao OtimizadorDroid executar comandos privilegiados
(`pm compile`) sem root. Shizuku é licenciado sob Apache License 2.0.

A lista de classificação de apps do sistema vem do
[Universal Android Debloater Next Generation](https://github.com/Universal-Debloater-Alliance/universal-android-debloater-next-generation)
(GPL-3.0) e do [App Manager](https://github.com/MuntashirAkon/AppManager) (GPL-3.0 / Apache-2.0);
a interface foi inspirada no [Canta](https://github.com/samolego/Canta).

O OtimizadorDroid não é afiliado a nenhum desses projetos nem endossado por eles.

## Licença

MIT — veja o arquivo [LICENSE](LICENSE).
