# OtimizadorDroid

App Android nativo (Kotlin + Jetpack Compose) que otimiza o desempenho dos seus apps
recompilando-os via ART (`pm compile`), usando o **Shizuku** para permissões
privilegiadas sem precisar de root no aparelho. Todo o estado fica salvo localmente
(Room/SQLite) — o app não tem servidor, não pede permissão de internet e não coleta
nem envia nenhum dado seu para fora do aparelho.

## Funcionalidades

- **Otimização manual** — escolha entre modo Rápido (`speed-profile`, guiado pelo uso
  real do app) ou Completo (`speed`, recompilação AOT total).
- **Agendamento automático** — crie grupos de apps (com o nome que você quiser) e
  programe horários exatos (hora, minuto e até segundos) para eles se otimizarem
  sozinhos, mesmo com o app fechado. Roda via alarme exato (`AlarmManager`), não
  depende do app estar aberto.
- **Histórico de execuções** — veja quais agendamentos rodaram, quando, e se deu tudo
  certo ou algum app deu erro.
- **Apps Restritos** — exclua apps específicos da otimização, individualmente ou em
  lote, com um gesto de arrastar.
- **10 idiomas**: Português (Brasil e Portugal), Inglês, Espanhol, Romeno, Francês,
  Chinês, Japonês, Coreano e Hindi.
- **Log de depuração exportável** — grava as ações do app e informações do aparelho
  (marca, modelo, versão do Android) para ajudar a diagnosticar problemas específicos
  de um dispositivo.
- Interface "Liquid Glass" com opacidade ajustável, tema claro/escuro.

## Como abrir e compilar

1. Clone este repositório e abra a pasta no **Android Studio** (recomendado: a versão
   mais recente estável).
2. Deixe o Gradle sincronizar (baixa o wrapper e as dependências — precisa de internet).
   Se aparecer erro de **"Incompatible Gradle JVM version"**, troque o JDK do projeto
   para a versão **17 ou 21** em *File > Settings > Build, Execution, Deployment >
   Build Tools > Gradle* (o JDK 25, se vier selecionado por padrão, não funciona).
3. `minSdk 26` (Android 8.0+), `targetSdk/compileSdk 34`. Use um **aparelho físico**
   — o Shizuku não funciona bem em todos os emuladores.
4. Instale o app **[Shizuku](https://github.com/RikkaApps/Shizuku)** no aparelho e
   inicie o serviço dele (via depuração sem fio/ADB, ou root, dependendo do que seu
   aparelho suporta).
5. Rode o OtimizadorDroid. Na primeira abertura, aceite os Termos, conceda a permissão
   de notificação e, se possível, libere a otimização de bateria (evita que o sistema
   mate o app durante uma otimização longa com a tela apagada).
6. Nas Configurações ou na Início, toque em "Conceder acesso via Shizuku" para
   autorizar.

## Sobre os modos de compilação

- **`speed-profile`** (Otimização Rápida): modo padrão do ART, guiado por perfil de
  uso real — mais rápido de gerar, é o que o próprio Android já faz sozinho em segundo
  plano normalmente.
- **`speed`** (Otimização Completa): compilação AOT completa e agressiva, recompila o
  app inteiro de uma vez. Demora mais, mas maximiza o desempenho.

Ambos são comandos reais e documentados do Android (`pm compile`) — não é preciso
root, só o nível de acesso que o Shizuku concede (equivalente a uma sessão `adb shell`).

## Limitação conhecida: agendamento + depuração sem fio

Se você ativa o Shizuku por **depuração sem fio** (em vez de root ou cabo USB), a
conexão pode cair quando o celular entra em sono profundo com a tela apagada — isso é
uma limitação do próprio Shizuku/Android, documentada pela comunidade, e está fora do
controle deste app. O OtimizadorDroid já lida com isso da melhor forma possível: avisa
você com uma notificação quando um agendamento falha por esse motivo, e tenta de novo
automaticamente. Com root ou cabo USB conectado, esse problema não acontece.

## Privacidade

Sem servidor, sem coleta de dados, sem anúncios, sem SDKs de analytics. Veja o texto
completo da Política de Privacidade dentro do próprio app (Configurações > Sobre >
Política de Privacidade).

## Créditos

Este app depende do [Shizuku](https://github.com/RikkaApps/Shizuku),
criado por [RikkaW](https://github.com/RikkaW) e mantido pela
[RikkaApps](https://github.com/RikkaApps). É o Shizuku que permite ao
OtimizadorDroid executar comandos privilegiados (`pm compile`) sem root.
Licenciado sob Apache License 2.0.

O OtimizadorDroid não é afiliado ao projeto Shizuku nem endossado por ele.

## Licença

MIT — veja o arquivo [LICENSE](LICENSE).
