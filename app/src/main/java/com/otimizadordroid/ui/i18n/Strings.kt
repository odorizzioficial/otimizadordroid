package com.otimizadordroid.ui.i18n

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * All user-facing text in the app, in one place. The app lets people pick a language
 * from the Configurações screen independently of the phone's system language, so we
 * can't rely on res/values-xx qualifiers alone - this class is looked up manually
 * from the stored language preference and provided app-wide via [LocalStrings].
 */
data class Strings(
    // Bottom navigation
    val navHome: String,
    val navOptimize: String,
    val navSchedule: String,
    val navSettings: String,
    val topBarTitle: String,

    // Home
    val systemStatus: String,
    val readyToOptimize: String,
    val waitingShizukuPermission: String,
    val shizukuNotFound: String,
    val shizukuDisabled: String,
    val shizukuConnecting: String,
    val appsDetected: (Int) -> String,
    val grantShizukuAccess: String,
    val modeSpeedNormalTitle: String,
    val modeSpeedNormalDesc: String,
    val aboutSpeedNormalDesc: String,
    val modeSpeedCompleteTitle: String,
    val modeSpeedCompleteDesc: String,
    val aboutSpeedCompleteDesc: String,
    val modeExtremeTitle: String,
    val modeExtremeDesc: String,
    val aboutExtremeDesc: String,
    val optimizeNow: String,

    // Progress
    val globalStatus: String,
    val percentCompleted: (Int) -> String,
    val processing: String,
    val paused: String,
    val stopped: String,
    val optimizingCount: (Int, Int) -> String,
    val newOptimization: String,
    val pauseOptimization: String,
    val startOptimization: String,
    val statusOptimized: (String) -> String,
    val statusSkipped: String,
    val statusError: String,
    val statusOptimizing: String,
    val statusWaiting: String,
    val statusPending: String,
    val appDetailPackage: String,
    val appDetailMode: String,
    val appDetailTimestamp: String,
    val appDetailLog: String,
    val appDetailNoLog: String,
    val appDetailClose: String,
    val selectedCount: (Int) -> String,
    val cancelSelection: String,
    val optimizeSelected: (Int) -> String,
    val addToExceptions: String,
    val removeFromExceptions: String,
    val excludedLabel: String,
    val exceptionListButton: (Int) -> String,
    val exceptionListTitle: String,
    val exceptionListEmpty: String,
    val removeAction: String,
    val addSelectionToExceptions: String,
    val removeSelectedExceptions: String,
    val exceptionSelectedCount: (Int) -> String,
    val removeSelectionFromList: String,
    val restrictedAppsButton: String,
    val restrictedAppsCount: (Int) -> String,
    val systemAppsButton: String,
    val searchAppsButton: String,
    val selectAllButton: String,
    val deselectAllButton: String,

    // Settings
    val settingsTitle: String,
    val settingsSubtitle: String,
    val systemIntegration: String,
    val shizukuStatus: String,
    val shizukuStatusDesc: String,
    val shizukuActive: String,
    val shizukuInactive: String,
    val shizukuAuthorize: String,
    val shizukuInstall: String,
    val includeSystemApps: String,
    val languageSection: String,
    val langPortuguese: String,
    val langEnglish: String,
    val langSpanish: String,
    val langRomanian: String,
    val langFrench: String,
    val langChinese: String,
    val langJapanese: String,
    val langKorean: String,
    val langHindi: String,
    val langPortugal: String,
    val scheduleTitle: String,
    val scheduleSubtitle: String,
    val scheduleWarningTitle: String,
    val scheduleWarningDesc: String,
    val scheduleExactAlarmWarningTitle: String,
    val scheduleExactAlarmWarningDesc: String,
    val scheduleExactAlarmWarningButton: String,
    val scheduleGroupsSection: String,
    val scheduleCreateGroupButton: String,
    val scheduleGroupsEmpty: String,
    val scheduleGroupNamePlaceholder: String,
    val scheduleAppsCount: (Int) -> String,
    val scheduleListSection: String,
    val scheduleCreateButton: String,
    val scheduleNeedsGroupFirst: String,
    val scheduleListEmpty: String,
    val scheduleEveryDay: String,
    val scheduleNamePlaceholder: String,
    val scheduleTimeLabel: String,
    val scheduleDaysLabel: String,
    val scheduleDaysHint: String,
    val scheduleModeLabel: String,
    val scheduleSecondsLabel: String,
    val scheduleEnabledLabel: String,
    val scheduleSaveButton: String,
    val scheduleHistorySection: String,
    val scheduleHistoryEmpty: String,
    val scheduleHistoryResult: (Int, Int) -> String,
    val scheduleClearHistoryButton: String,
    val appearance: String,
    val darkMode: String,
    val lightMode: String,
    val aboutSection: String,
    val aboutShizukuTitle: String,
    val shizukuExplanation: String,
    val manageInShizukuApp: String,
    val shizukuBatteryButton: String,
    val shizukuBatteryDesc: String,
    val appVersionLabel: String,
    val languageMenuDesc: String,
    val appearanceMenuDesc: String,
    val aboutMenuDesc: String,
    val backAction: String,
    val liquidGlassToggle: String,
    val liquidGlassDesc: String,
    val glassOpacityLabel: (Int) -> String,
    val glassOpacityDesc: String,
    val addAppButton: String,
    val addAppDialogTitle: String,
    val addAppSearchPlaceholder: String,
    val addAppEmpty: String,
    val addAppConfirmButton: (Int) -> String,
    val completedStatus: String,
    val refreshAppsButton: String,
    val termsSection: String,
    val termsMenuDesc: String,
    val termsBody: String,
    val termsAcceptButton: String,
    val termsGateTitle: String,
    val debugLogToggle: String,
    val debugLogDesc: String,
    val debugLogSection: String,
    val debugLogMenuDesc: String,
    val debugLogRecordingIndicator: String,
    val notificationPermissionTitle: String,
    val notificationPermissionDesc: String,
    val notificationPermissionContinue: String,
    val batteryOptimizationButton: String,
    val batteryOptimizationDesc: String,
    val batteryOptimizationActive: String,
    val batteryOptimizationInactive: String,
    val batteryOptimizationActivate: String,
    val keepScreenOnToggle: String,
    val keepScreenOnDesc: String,
    val keepScreenOnMenuDesc: String,
    val screenDimDelayLabel: (Int) -> String,
    val screenDimDelayDesc: String,
    val screenDimOnlyWhileOptimizingWarning: String,
    val exportLogsButton: String,
    val openLogFolderButton: String,
    val logsSavedMessage: (String) -> String,
    val logsSaveFailed: String,
    val exportFolderDefault: String,
    val changeDownloadFolderButton: String,
    val exportFolderCustom: (String) -> String,
    val exportFolderReset: String,
    val privacySection: String,
    val privacyMenuDesc: String,
    val privacyBody: String,
    val dataSafetySection: String,
    val dataSafetyBody: String,
    val shizukuInfoSection: String,
    val shizukuInfoBody: String
)

val PortugueseStrings = Strings(
    navHome = "Início",
    navOptimize = "Otimizar",
    navSchedule = "Agendar",
    navSettings = "Configurações",
    topBarTitle = "OtimizadorDroid",

    systemStatus = "Status do Sistema",
    readyToOptimize = "Pronto para Otimizar",
    waitingShizukuPermission = "Aguardando permissão do Shizuku",
    shizukuNotFound = "Shizuku não encontrado",
    shizukuDisabled = "Shizuku desativado",
    shizukuConnecting = "Conectando ao Shizuku...",
    appsDetected = { count -> "$count aplicativos detectados" },
    grantShizukuAccess = "Conceder acesso via Shizuku",
    modeSpeedNormalTitle = "Otimização Rápida",
    modeSpeedNormalDesc = "Otimização baseada no uso, com instalação rápida e desempenho equilibrado.",
    aboutSpeedNormalDesc = "Usa o modo speed-profile, padrão do ART: guiado pelo perfil de uso real do app, compila só os trechos \"quentes\" identificados enquanto você usa. Mais rápido de gerar - é o que o próprio Android faz sozinho em segundo plano normalmente.",
    modeSpeedCompleteTitle = "Otimização Completa",
    modeSpeedCompleteDesc = "Otimização máxima, com maior tempo de compilação e melhor desempenho na execução.",
    aboutSpeedCompleteDesc = "Usa o modo speed: compilação AOT completa e agressiva, recompila o app inteiro de uma vez (não depende de perfil de uso). Demora mais, mas maximiza o desempenho porque nada fica interpretado/just-in-time depois.",
    modeExtremeTitle = "Otimização Extrema",
    modeExtremeDesc = "O máximo que o Android consegue extrair de performance - compila absolutamente tudo, sem exceção.",
    aboutExtremeDesc = "Usa o modo everything: o filtro de compilação mais agressivo do ART, força a compilação AOT de literalmente todos os métodos, inclusive os que o próprio modo speed normalmente pula (métodos muito grandes, por exemplo). Demora mais que o modo Completo, mas espreme o último pouco de desempenho possível.",
    optimizeNow = "Otimizar Agora",

    globalStatus = "STATUS GLOBAL",
    percentCompleted = { pct -> "$pct% Concluído" },
    processing = "Processando",
    paused = "Pausado",
    stopped = "Parado",
    optimizingCount = { done, total -> "Otimizando $done de $total aplicativos..." },
    newOptimization = "Nova Otimização",
    pauseOptimization = "Pausar Otimização",
    startOptimization = "Iniciar Otimização",
    statusOptimized = { mode -> "Otimizado ($mode)" },
    statusSkipped = "Ignorado (já otimizado)",
    statusError = "Erro ao compilar",
    statusOptimizing = "Compilando...",
    statusWaiting = "Na fila...",
    statusPending = "Aguardando...",
    appDetailPackage = "Pacote",
    appDetailMode = "Modo usado",
    appDetailTimestamp = "Otimizado em",
    appDetailLog = "Saída do comando (pm compile)",
    appDetailNoLog = "Ainda não foi otimizado - sem saída de comando para mostrar.",
    appDetailClose = "Fechar",
    selectedCount = { n -> "$n selecionado(s)" },
    cancelSelection = "Cancelar",
    optimizeSelected = { n -> "Otimizar Selecionados ($n)" },
    addToExceptions = "Adicionar à lista de exceção",
    removeFromExceptions = "Remover da lista de exceção",
    excludedLabel = "Não será otimizado",
    exceptionListButton = { n -> "Exceções ($n)" },
    exceptionListTitle = "Lista de Exceção",
    exceptionListEmpty = "Nenhum app na lista de exceção.",
    removeAction = "Remover",
    addSelectionToExceptions = "Adicionar seleção à exceção",
    removeSelectedExceptions = "Remover Selecionados",
    exceptionSelectedCount = { n -> "$n selecionado(s)" },
    removeSelectionFromList = "Remover da lista",
    restrictedAppsButton = "Apps Restritos",
    restrictedAppsCount = { n -> "Apps Restritos ($n)" },
    systemAppsButton = "Apps do Sistema",
    searchAppsButton = "Pesquisar",
    selectAllButton = "Selecionar tudo",
    deselectAllButton = "Desmarcar tudo",

    settingsTitle = "Configurações",
    settingsSubtitle = "Ajuste as preferências do sistema e opções de integração.",
    systemIntegration = "Integração do Sistema",
    shizukuStatus = "Status do Shizuku",
    shizukuStatusDesc = "Acesso a APIs protegidas do sistema.",
    shizukuActive = "Ativo",
    shizukuInactive = "Inativo",
    shizukuAuthorize = "Autorizar",
    shizukuInstall = "Instalar",
    includeSystemApps = "Incluir apps do sistema",
    languageSection = "Idioma",
    langPortuguese = "Português (Brasil)",
    langEnglish = "Inglês",
    langSpanish = "Espanhol",
    langRomanian = "Romeno",
    langFrench = "Francês",
    langChinese = "Chinês",
    langJapanese = "Japonês",
    langKorean = "Coreano",
    langHindi = "Hindi",
    langPortugal = "Português (Portugal)",
    scheduleTitle = "Agendar",
    scheduleSubtitle = "Crie grupos com os apps que você quiser e programe o horário que preferir para eles se otimizarem sozinhos.",
    scheduleWarningTitle = "Atenção: depuração sem fio",
    scheduleWarningDesc = "Se você ativa o Shizuku por depuração sem fio, os horários podem atrasar quando o celular dorme profundamente (a conexão do Shizuku pode cair). O app tenta de novo automaticamente a cada 15 minutos. Com root ou cabo USB, isso não acontece.",
    scheduleExactAlarmWarningTitle = "Permissão de alarme exato necessária",
    scheduleExactAlarmWarningDesc = "Para os horários rodarem no minuto certo (não só a cada 15 min), o Android exige uma permissão extra a partir da versão 12.",
    scheduleExactAlarmWarningButton = "Conceder permissão",
    scheduleGroupsSection = "Grupos",
    scheduleCreateGroupButton = "Criar grupo",
    scheduleGroupsEmpty = "Nenhum grupo criado ainda. Crie um grupo com o nome que você quiser para começar.",
    scheduleGroupNamePlaceholder = "Escolha um nome para o grupo",
    scheduleAppsCount = { n -> "$n app(s)" },
    scheduleListSection = "Horários",
    scheduleCreateButton = "Criar horário",
    scheduleNeedsGroupFirst = "Crie um grupo primeiro para poder agendar um horário.",
    scheduleListEmpty = "Nenhum horário programado ainda.",
    scheduleEveryDay = "Todo dia",
    scheduleNamePlaceholder = "Escolha um nome para este horário",
    scheduleTimeLabel = "Horário",
    scheduleDaysLabel = "Dias da semana",
    scheduleDaysHint = "Deixe tudo desmarcado para rodar todo dia.",
    scheduleModeLabel = "Modo de otimização",
    scheduleSecondsLabel = "Segundos",
    scheduleEnabledLabel = "Horário ativado",
    scheduleSaveButton = "Salvar horário",
    scheduleHistorySection = "Histórico",
    scheduleHistoryEmpty = "Nenhuma execução programada ainda.",
    scheduleHistoryResult = { ok, err -> if (err > 0) "$ok ok, $err erro(s)" else "$ok ok" },
    scheduleClearHistoryButton = "Limpar",
    appearance = "Aparência",
    darkMode = "Modo Escuro",
    lightMode = "Modo Claro",
    aboutSection = "Sobre",
    aboutShizukuTitle = "Shizuku",
    shizukuExplanation = "Permite que o OtimizadorDroid execute operações avançadas de otimização sem precisar de root direto.",
    appVersionLabel = "Versão do aplicativo",
    manageInShizukuApp = "Gerenciar no app Shizuku",
    shizukuBatteryButton = "Liberar bateria para o Shizuku",
    shizukuBatteryDesc = "Em depuração sem fio, o Shizuku pode se desconectar quando a tela dorme profundamente. Liberar a bateria dele também ajuda a manter a conexão.",
    languageMenuDesc = "Escolha o idioma do aplicativo",
    appearanceMenuDesc = "Tema, cores e efeitos visuais",
    aboutMenuDesc = "Modos de otimização, Shizuku e versão",
    backAction = "Voltar",
    liquidGlassToggle = "Efeito Vidro",
    liquidGlassDesc = "Fundo animado e vidro translúcido. Desative para um visual mais simples e leve.",
    glassOpacityLabel = { pct -> "Transparência do vidro: $pct%" },
    glassOpacityDesc = "Arraste para deixar os cards mais transparentes (mais vidro) ou mais sólidos (mais leve para o celular).",
    addAppButton = "Adicionar app",
    addAppDialogTitle = "Encontrar aplicativo",
    addAppSearchPlaceholder = "Buscar por nome...",
    addAppEmpty = "Nenhum app encontrado.",
    refreshAppsButton = "Atualizar",
    addAppConfirmButton = { n -> "Adicionar à lista ($n)" },
    completedStatus = "Concluído",
    termsSection = "Termos de Uso e Responsabilidade",
    termsMenuDesc = "Riscos, limitações e responsabilidade do usuário",
    termsBody = """O OtimizadorDroid executa operações reais no sistema Android através do Shizuku, incluindo recompilação de aplicativos (pm compile) com privilégios elevados de shell. Ao usar este aplicativo, você reconhece que:

• As Otimizações Completa e Extrema podem levar bastante tempo e consumir bateria e processamento durante a recompilação - a Extrema especialmente, por recompilar literalmente tudo, sem exceção.
• Embora o Android trate essas operações de forma segura, interromper o processo no meio pode deixar um app temporariamente com a otimização incompleta (sem causar dano permanente).
• Excluir um app de sistema por engano da lista de exceção não afeta o funcionamento dele - a exceção só impede a recompilação, nunca desinstala ou desativa nada.
• Este aplicativo não é afiliado ao Google, à Android Open Source Project nem ao projeto Shizuku.
• O uso é de inteira responsabilidade do usuário. O desenvolvedor não se responsabiliza por eventuais instabilidades, lentidão temporária ou qualquer outro efeito colateral resultante do uso deste aplicativo.""",
    termsAcceptButton = "OK, entendi e aceito",
    termsGateTitle = "Antes de começar",
    debugLogToggle = "Registrar log de depuração",
    debugLogDesc = "Ative antes de reproduzir um problema e desative depois de reproduzir. Depois, use \"Exportar logs\" abaixo para salvar tudo em um arquivo .txt.",
    debugLogSection = "Log de Depuração",
    debugLogMenuDesc = "Ative para diagnosticar problemas e exporte o resultado",
    debugLogRecordingIndicator = "Gravando log",
    notificationPermissionTitle = "Notificações",
    notificationPermissionDesc = "O OtimizadorDroid roda a otimização de verdade em segundo plano, mesmo com a tela apagada. Para você acompanhar o progresso, precisamos da sua permissão para mostrar uma notificação.",
    notificationPermissionContinue = "Continuar",
    batteryOptimizationButton = "Otimização de Bateria",
    batteryOptimizationDesc = "Alguns celulares (Xiaomi, Samsung, etc.) matam o app durante a otimização com a tela desligada, mesmo com a notificação ativa. Libere aqui para a otimização rodar até o fim de forma confiável.",
    batteryOptimizationActive = "Ativada",
    batteryOptimizationInactive = "Desativada",
    batteryOptimizationActivate = "Ativar",
    keepScreenOnToggle = "Manter tela ligada durante a otimização",
    keepScreenOnDesc = "A tela pode escurecer e parecer desligada depois de alguns segundos, só para economizar bateria - mas o aparelho não trava nem dorme de verdade, então a otimização continua rodando normalmente. Recomendado para celulares que não funcionam direito com a tela bloqueada. A maioria não precisa disso.",
    keepScreenOnMenuDesc = "Evitar que a otimização pare com a tela apagada",
    screenDimDelayLabel = { s -> "Escurecer depois de $s segundos" },
    screenDimDelayDesc = "Depois desse tempo, a tela fica preta na hora - mas o aparelho continua acordado, sem travar nem dormir de verdade.",
    screenDimOnlyWhileOptimizingWarning = "Atenção: esse recurso só funciona enquanto o app está de fato otimizando - não mantém a tela ligada fora disso.",
    exportLogsButton = "Exportar log de depuração e erro",
    openLogFolderButton = "Abrir pasta do log",
    logsSavedMessage = { filename -> "Log salvo em $filename" },
    logsSaveFailed = "Não foi possível salvar o log.",
    exportFolderDefault = "Salva na pasta Download como padrão.",
    changeDownloadFolderButton = "Mudar a pasta de Download",
    exportFolderCustom = { name -> "Salvando em: $name" },
    exportFolderReset = "Voltar para a pasta Download padrão",
    privacySection = "Política de Privacidade",
    privacyMenuDesc = "O que o app acessa, guarda e nunca compartilha",
    privacyBody = """POLÍTICA DE PRIVACIDADE DO OTIMIZADORDROID

1. Dados que o aplicativo acessa
O OtimizadorDroid acessa a lista de aplicativos instalados no seu celular (nome e identificador de pacote) através do sistema Android, para montar a lista de apps que podem ser otimizados. Também gera e guarda, para cada app, o status da otimização (se já foi compilado, quando, com qual modo, e a saída de texto do comando de compilação).

2. Onde esses dados ficam
Todos os dados acima ficam guardados exclusivamente no seu celular, em um banco de dados local e em preferências do próprio aplicativo. O OtimizadorDroid não possui servidor próprio, não solicita permissão de internet e não envia nenhum desses dados para fora do seu aparelho automaticamente.

3. Log de depuração e log de erro
Ao ativar manualmente a opção "Registrar log de depuração" (em Configurações), o app passa a gravar localmente, em um arquivo de texto, os comandos executados e suas respostas, incluindo nomes de pacotes dos apps otimizados. Da mesma forma, se o app travar, um registro técnico do erro é salvo automaticamente em um arquivo local. Esses arquivos só saem do seu celular se você mesmo, manualmente, tocar em exportar e compartilhar o arquivo com alguém - o app nunca os envia sozinho.

4. Compartilhamento com terceiros
O OtimizadorDroid não compartilha, vende ou transmite nenhum dado seu para terceiros, servidores próprios ou de terceiros, redes de publicidade ou serviços de estatística. Não existe nenhuma biblioteca de rastreamento, anúncios ou coleta de dados integrada ao aplicativo.

5. Shizuku
Para executar a otimização, o OtimizadorDroid se conecta ao Shizuku, um projeto de código aberto de terceiros, não afiliado ao desenvolvedor deste app. Essa conexão acontece inteiramente no seu próprio aparelho, sem envolver internet, e serve apenas para que o Shizuku execute, com a permissão que você concedeu a ele, o comando de otimização solicitado.

6. Permissões do aplicativo
Consultar apps instalados (montar a lista), notificações (mostrar o progresso), executar em primeiro plano e não deixar a tela dormir (para a otimização não ser interrompida), e ignorar otimização de bateria (opcional, você decide). O app NÃO solicita câmera, microfone, contatos, localização, SMS, ligações ou internet.

7. Seus direitos
Como todos os dados ficam só no seu celular, você tem controle total: pode limpar o cache/dados do app pelas configurações do Android a qualquer momento, apagando tudo que foi armazenado localmente. Desinstalar o app remove todos os dados junto.

8. Alterações
Esta política pode ser atualizada caso o aplicativo passe a acessar novos dados no futuro; a versão mais recente sempre estará disponível aqui, dentro do app.""",
    dataSafetySection = "Segurança dos Dados",
    dataSafetyBody = """RESUMO DE SEGURANÇA DOS DADOS

• Coleta de dados: o OtimizadorDroid não coleta nenhum dado pessoal (nome, e-mail, telefone, localização, contatos, fotos, etc.).

• Dados processados no aparelho: lista de apps instalados e status de otimização - processados e guardados apenas localmente, nunca enviados para fora do celular.

• Conexão com a internet: o app não solicita permissão de internet e não consegue se conectar a nenhum servidor.

• Compartilhamento com terceiros: nenhum. Não há SDKs de publicidade, analytics ou rastreamento.

• Criptografia em trânsito: não aplicável, já que nenhum dado é transmitido.

• Exclusão de dados: limpar o cache/dados do app ou desinstalá-lo remove tudo imediatamente.

• Logs técnicos (depuração/erro): só existem se você ativar manualmente. Quando ativado, também registra as ações realizadas no app (como adicionar/remover apps da lista ou dos restritos) e informações do próprio aparelho (marca, modelo e versão do Android), só para ajudar a diagnosticar problemas específicos daquele aparelho. Fica salvo localmente, e só sai do aparelho se você mesmo exportar e compartilhar o arquivo.

Este resumo reflete exatamente o comportamento do código do aplicativo e pode ser usado como referência ao preencher a seção "Segurança dos dados" do Google Play Console.""",
    shizukuInfoSection = "Sobre o Shizuku",
    shizukuInfoBody = """O QUE É O SHIZUKU

Shizuku é um projeto de código aberto, de terceiros, que permite que aplicativos comuns executem operações do sistema Android que normalmente exigiriam root - como recompilar apps (comando `pm compile`) - usando o mesmo nível de acesso que o computador tem quando conectado por ADB.

O OtimizadorDroid NÃO é afiliado, patrocinado ou endossado pelo projeto Shizuku ou seus desenvolvedores. É apenas um app que integra a API pública do Shizuku para poder otimizar seus aplicativos sem exigir que seu celular tenha root.

Como funciona na prática
1. Você instala o app Shizuku separadamente e inicia o serviço dele (geralmente via depuração sem fio/ADB).
2. Você concede manualmente permissão para o OtimizadorDroid usar o Shizuku - essa permissão pode ser revogada a qualquer momento, direto pelo app do Shizuku.
3. A partir daí, o OtimizadorDroid pode pedir ao Shizuku para rodar o comando `pm compile` nos apps que você escolher.

Essa conexão acontece inteiramente no seu aparelho, sem internet envolvida. O OtimizadorDroid só recebe de volta o texto de saída desse comando (ex.: sucesso ou erro), nada além disso.

Responsabilidade
O Shizuku tem seu próprio código, política de privacidade e termos - recomendamos consultar diretamente o projeto Shizuku para detalhes sobre o funcionamento interno dele. O OtimizadorDroid é responsável apenas pelo uso que faz da API pública do Shizuku, descrito acima.""",
)

val EnglishStrings = Strings(
    navHome = "Home",
    navOptimize = "Optimize",
    navSchedule = "Schedule",
    navSettings = "Settings",
    topBarTitle = "Droid Optimizer",

    systemStatus = "System Status",
    readyToOptimize = "Ready to Optimize",
    waitingShizukuPermission = "Waiting for Shizuku permission",
    shizukuNotFound = "Shizuku not found",
    shizukuDisabled = "Shizuku disabled",
    shizukuConnecting = "Connecting to Shizuku...",
    appsDetected = { count -> "$count apps detected" },
    grantShizukuAccess = "Grant access via Shizuku",
    modeSpeedNormalTitle = "Quick Optimization",
    modeSpeedNormalDesc = "Usage-based optimization, with fast setup and balanced performance.",
    aboutSpeedNormalDesc = "Uses ART's default speed-profile mode: guided by the app's real usage profile, only compiling the \"hot\" code paths identified while you use it. Faster to generate - this is what Android itself already does in the background normally.",
    modeSpeedCompleteTitle = "Full Optimization",
    modeSpeedCompleteDesc = "Maximum optimization, with longer compile time and better runtime performance.",
    aboutSpeedCompleteDesc = "Uses the speed mode: full, aggressive AOT compilation, recompiling the whole app at once (not usage-profile dependent). Takes longer, but maximizes performance since nothing stays interpreted/just-in-time afterward.",
    modeExtremeTitle = "Extreme Optimization",
    modeExtremeDesc = "The absolute most performance Android can squeeze out - compiles everything, no exceptions.",
    aboutExtremeDesc = "Uses the everything mode: ART's most aggressive compiler filter, forcing AOT compilation of literally every method, including ones the speed mode itself normally skips (very large methods, for example). Takes longer than Complete mode, but squeezes out the last bit of possible performance.",
    optimizeNow = "Optimize Now",

    globalStatus = "GLOBAL STATUS",
    percentCompleted = { pct -> "$pct% Complete" },
    processing = "Processing",
    paused = "Paused",
    stopped = "Stopped",
    optimizingCount = { done, total -> "Optimizing $done of $total apps..." },
    newOptimization = "New Optimization",
    pauseOptimization = "Pause Optimization",
    startOptimization = "Start Optimization",
    statusOptimized = { mode -> "Optimized ($mode)" },
    statusSkipped = "Skipped (already optimized)",
    statusError = "Compile error",
    statusOptimizing = "Compiling...",
    statusWaiting = "In queue...",
    statusPending = "Waiting...",
    appDetailPackage = "Package",
    appDetailMode = "Mode used",
    appDetailTimestamp = "Optimized at",
    appDetailLog = "Command output (pm compile)",
    appDetailNoLog = "Not optimized yet - no command output to show.",
    appDetailClose = "Close",
    selectedCount = { n -> "$n selected" },
    cancelSelection = "Cancel",
    optimizeSelected = { n -> "Optimize Selected ($n)" },
    addToExceptions = "Add to exception list",
    removeFromExceptions = "Remove from exception list",
    excludedLabel = "Will not be optimized",
    exceptionListButton = { n -> "Exceptions ($n)" },
    exceptionListTitle = "Exception List",
    exceptionListEmpty = "No apps in the exception list.",
    removeAction = "Remove",
    addSelectionToExceptions = "Add selection to exceptions",
    removeSelectedExceptions = "Remove Selected",
    exceptionSelectedCount = { n -> "$n selected" },
    removeSelectionFromList = "Remove from list",
    restrictedAppsButton = "Restricted Apps",
    restrictedAppsCount = { n -> "Restricted Apps ($n)" },
    systemAppsButton = "System Apps",
    searchAppsButton = "Search",
    selectAllButton = "Select all",
    deselectAllButton = "Deselect all",

    settingsTitle = "Settings",
    settingsSubtitle = "Adjust system preferences and integration options.",
    systemIntegration = "System Integration",
    shizukuStatus = "Shizuku Status",
    shizukuStatusDesc = "Access to protected system APIs.",
    shizukuActive = "Active",
    shizukuInactive = "Inactive",
    shizukuAuthorize = "Authorize",
    shizukuInstall = "Install",
    includeSystemApps = "Include system apps",
    languageSection = "Language",
    langPortuguese = "Portuguese (Brazil)",
    langEnglish = "English",
    langSpanish = "Spanish",
    langRomanian = "Romanian",
    langFrench = "French",
    langChinese = "Chinese",
    langJapanese = "Japanese",
    langKorean = "Korean",
    langHindi = "Hindi",
    langPortugal = "Portuguese (Portugal)",
    scheduleTitle = "Schedule",
    scheduleSubtitle = "Create groups with whichever apps you want, and schedule whatever time works for you.",
    scheduleWarningTitle = "Warning: wireless debugging",
    scheduleWarningDesc = "If you activate Shizuku via wireless debugging, schedules can run late when the phone goes into deep sleep (Shizuku's connection can drop). The app automatically retries every 15 minutes. With root or a USB cable, this doesn't happen.",
    scheduleExactAlarmWarningTitle = "Exact alarm permission needed",
    scheduleExactAlarmWarningDesc = "For schedules to run at the exact minute (not just every ~15 min), Android requires an extra permission starting on version 12.",
    scheduleExactAlarmWarningButton = "Grant permission",
    scheduleGroupsSection = "Groups",
    scheduleCreateGroupButton = "Create group",
    scheduleGroupsEmpty = "No groups yet. Create one with any name you like to get started.",
    scheduleGroupNamePlaceholder = "Pick a name for the group",
    scheduleAppsCount = { n -> "$n app(s)" },
    scheduleListSection = "Schedules",
    scheduleCreateButton = "Create schedule",
    scheduleNeedsGroupFirst = "Create a group first before scheduling a time.",
    scheduleListEmpty = "No schedules set up yet.",
    scheduleEveryDay = "Every day",
    scheduleNamePlaceholder = "Pick a name for this schedule",
    scheduleTimeLabel = "Time",
    scheduleDaysLabel = "Days of the week",
    scheduleDaysHint = "Leave all unchecked to run every day.",
    scheduleModeLabel = "Optimization mode",
    scheduleSecondsLabel = "Seconds",
    scheduleEnabledLabel = "Schedule enabled",
    scheduleSaveButton = "Save schedule",
    scheduleHistorySection = "History",
    scheduleHistoryEmpty = "No scheduled runs yet.",
    scheduleHistoryResult = { ok, err -> if (err > 0) "$ok ok, $err error(s)" else "$ok ok" },
    scheduleClearHistoryButton = "Clear",
    appearance = "Appearance",
    darkMode = "Dark Mode",
    lightMode = "Light Mode",
    aboutSection = "About",
    aboutShizukuTitle = "Shizuku",
    shizukuExplanation = "Lets OtimizadorDroid run advanced optimization operations without needing direct root.",
    appVersionLabel = "App version",
    manageInShizukuApp = "Manage in the Shizuku app",
    shizukuBatteryButton = "Exempt Shizuku from battery optimization",
    shizukuBatteryDesc = "Over wireless debugging, Shizuku can disconnect when the phone goes into deep sleep. Exempting its battery use too helps keep the connection alive.",
    languageMenuDesc = "Choose the app language",
    appearanceMenuDesc = "Theme, colors and visual effects",
    aboutMenuDesc = "Optimization modes, Shizuku and version",
    backAction = "Back",
    liquidGlassToggle = "Glass Effect",
    liquidGlassDesc = "Animated background and translucent glass. Turn off for a simpler, lighter look.",
    glassOpacityLabel = { pct -> "Glass transparency: $pct%" },
    glassOpacityDesc = "Drag to make cards more see-through (more glass) or more solid (lighter on the phone).",
    addAppButton = "Add app",
    addAppDialogTitle = "Find app",
    addAppSearchPlaceholder = "Search by name...",
    addAppEmpty = "No apps found.",
    refreshAppsButton = "Refresh",
    addAppConfirmButton = { n -> "Add to list ($n)" },
    completedStatus = "Completed",
    termsSection = "Terms of Use and Responsibility",
    termsMenuDesc = "Risks, limitations and user responsibility",
    termsBody = """OtimizadorDroid performs real operations on your Android system through Shizuku, including recompiling apps (pm compile) with elevated shell privileges. By using this app, you acknowledge that:

• Complete and Extreme Optimization can take a while and use battery/CPU during recompilation - Extreme especially, since it recompiles literally everything, no exceptions.
• Although Android handles these operations safely, interrupting the process mid-way may leave an app's optimization temporarily incomplete (no permanent damage).
• Excluding a system app by mistake doesn't affect how it works - exclusion only prevents recompilation, it never uninstalls or disables anything.
• This app isn't affiliated with Google, the Android Open Source Project, or the Shizuku project.
• Use is entirely at your own responsibility. The developer isn't liable for any instability, temporary slowdown, or other side effect resulting from using this app.""",
    termsAcceptButton = "OK, I understand and accept",
    termsGateTitle = "Before you start",
    debugLogToggle = "Record debug log",
    debugLogDesc = "Turn on before reproducing an issue and off after. Then use \"Export logs\" below to save everything to a .txt file.",
    debugLogSection = "Debug Log",
    debugLogMenuDesc = "Turn on to diagnose issues and export the result",
    debugLogRecordingIndicator = "Recording log",
    notificationPermissionTitle = "Notifications",
    notificationPermissionDesc = "OtimizadorDroid genuinely runs optimization in the background, even with the screen off. To let you follow its progress, we need permission to show a notification.",
    notificationPermissionContinue = "Continue",
    batteryOptimizationButton = "Battery Optimization",
    batteryOptimizationDesc = "Some phones (Xiaomi, Samsung, etc.) kill the app during optimization with the screen off, even with the notification active. Exempt it here so the run finishes reliably.",
    batteryOptimizationActive = "Active",
    batteryOptimizationInactive = "Inactive",
    batteryOptimizationActivate = "Activate",
    keepScreenOnToggle = "Keep screen on during optimization",
    keepScreenOnDesc = "The screen may dim and look off after a few seconds, just to save battery - but the phone doesn't actually lock or go to deep sleep, so the optimization keeps running normally. Recommended for phones that don't work properly with the screen locked. Most phones don't need this.",
    keepScreenOnMenuDesc = "Avoid the optimization stopping with the screen off",
    screenDimDelayLabel = { s -> "Dim after $s seconds" },
    screenDimDelayDesc = "After that time, the screen turns black right away - but the device stays awake, without actually locking or sleeping.",
    screenDimOnlyWhileOptimizingWarning = "Warning: this feature only works while the app is actually optimizing - it doesn't keep the screen on outside of that.",
    exportLogsButton = "Export debug and error log",
    openLogFolderButton = "Open log folder",
    logsSavedMessage = { filename -> "Log saved to $filename" },
    logsSaveFailed = "Couldn't save the log.",
    exportFolderDefault = "Saves to the Download folder by default.",
    changeDownloadFolderButton = "Change Download folder",
    exportFolderCustom = { name -> "Saving to: $name" },
    exportFolderReset = "Reset to default Download folder",
    privacySection = "Privacy Policy",
    privacyMenuDesc = "What the app accesses, stores, and never shares",
    privacyBody = """OTIMIZADORDROID PRIVACY POLICY

1. Data the app accesses
OtimizadorDroid accesses the list of apps installed on your phone (name and package identifier) through the Android system, to build the list of apps that can be optimized. It also generates and stores, for each app, its optimization status (whether it was compiled, when, with which mode, and the compile command's text output).

2. Where that data lives
All the data above is stored exclusively on your phone, in a local database and in the app's own preferences. OtimizadorDroid has no server of its own, doesn't request internet permission, and never automatically sends any of this data off your device.

3. Debug log and error log
Manually turning on "Record debug log" (in Settings) makes the app log, locally to a text file, the commands it runs and their responses, including the package names of optimized apps. Similarly, if the app crashes, a technical error record is saved automatically to a local file. These files only leave your phone if you personally tap export and share the file with someone - the app never sends them on its own.

4. Sharing with third parties
OtimizadorDroid doesn't share, sell, or transmit any of your data to third parties, its own or third-party servers, ad networks, or analytics services. There's no tracking, advertising, or data-collection library built into the app.

5. Shizuku
To perform optimization, OtimizadorDroid connects to Shizuku, a third-party open-source project not affiliated with this app's developer. That connection happens entirely on your own device, no internet involved, and only serves to let Shizuku run, with the permission you granted it, the requested optimization command.

6. App permissions
Query installed apps (build the list), notifications (show progress), run in the foreground and keep the screen from sleeping (so optimization isn't interrupted), and ignore battery optimization (optional, your choice). The app does NOT request camera, microphone, contacts, location, SMS, calls, or internet.

7. Your rights
Since all data stays only on your phone, you have full control: you can clear the app's cache/data through Android's settings at any time, wiping everything stored locally. Uninstalling the app removes all data along with it.

8. Changes
This policy may be updated if the app starts accessing new data in the future; the latest version will always be available here, inside the app.""",
    dataSafetySection = "Data Safety",
    dataSafetyBody = """DATA SAFETY SUMMARY

• Data collection: OtimizadorDroid collects no personal data (name, email, phone, location, contacts, photos, etc.).

• Data processed on-device: installed app list and optimization status - processed and stored only locally, never sent off the phone.

• Internet connection: the app doesn't request internet permission and cannot connect to any server.

• Third-party sharing: none. No advertising, analytics, or tracking SDKs.

• Encryption in transit: not applicable, since no data is transmitted.

• Data deletion: clearing the app's cache/data or uninstalling it removes everything immediately.

• Technical logs (debug/error): only exist if you turn them on manually. When on, it also records actions taken in the app (like adding/removing apps from the list or restricted apps) and your device's own info (brand, model and Android version), just to help diagnose issues specific to that device. Stays saved locally, and only leaves the device if you personally export and share the file.

This summary reflects exactly the app's code behavior and can be used as a reference when filling out the "Data safety" section of the Google Play Console.""",
    shizukuInfoSection = "About Shizuku",
    shizukuInfoBody = """WHAT SHIZUKU IS

Shizuku is a third-party, open-source project that lets regular apps perform Android system operations that would normally require root - like recompiling apps (the `pm compile` command) - using the same access level your computer has when connected via ADB.

OtimizadorDroid is NOT affiliated with, sponsored by, or endorsed by the Shizuku project or its developers. It's simply an app that integrates Shizuku's public API to optimize your apps without requiring your phone to be rooted.

How it works in practice
1. You install the Shizuku app separately and start its service (usually via wireless debugging/ADB).
2. You manually grant OtimizadorDroid permission to use Shizuku - that permission can be revoked anytime, directly from the Shizuku app.
3. From then on, OtimizadorDroid can ask Shizuku to run the `pm compile` command on the apps you choose.

This connection happens entirely on your device, no internet involved. OtimizadorDroid only gets back that command's text output (e.g. success or error), nothing more.

Responsibility
Shizuku has its own code, privacy policy, and terms - we recommend checking the Shizuku project directly for details on how it works internally. OtimizadorDroid is only responsible for how it uses Shizuku's public API, as described above.""",
)

val SpanishStrings = Strings(
    navHome = "Inicio",
    navOptimize = "Optimizar",
    navSchedule = "Programar",
    navSettings = "Ajustes",
    topBarTitle = "Optimizador Droid",

    systemStatus = "Estado del Sistema",
    readyToOptimize = "Listo para Optimizar",
    waitingShizukuPermission = "Esperando permiso de Shizuku",
    shizukuNotFound = "Shizuku no encontrado",
    shizukuDisabled = "Shizuku desactivado",
    shizukuConnecting = "Conectando a Shizuku...",
    appsDetected = { count -> "$count aplicaciones detectadas" },
    grantShizukuAccess = "Conceder acceso vía Shizuku",
    modeSpeedNormalTitle = "Optimización Rápida",
    modeSpeedNormalDesc = "Optimización basada en el uso, con instalación rápida y rendimiento equilibrado.",
    aboutSpeedNormalDesc = "Usa el modo speed-profile, predeterminado de ART: guiado por el perfil de uso real de la app, compila solo los tramos \"calientes\" identificados mientras la usas. Más rápido de generar - es lo que el propio Android hace solo en segundo plano normalmente.",
    modeSpeedCompleteTitle = "Optimización Completa",
    modeSpeedCompleteDesc = "Optimización máxima, con mayor tiempo de compilación y mejor rendimiento en ejecución.",
    aboutSpeedCompleteDesc = "Usa el modo speed: compilación AOT completa y agresiva, recompila toda la app de una vez (no depende del perfil de uso). Tarda más, pero maximiza el rendimiento porque nada queda interpretado/just-in-time después.",
    modeExtremeTitle = "Optimización Extrema",
    modeExtremeDesc = "El máximo rendimiento que Android puede exprimir - compila absolutamente todo, sin excepciones.",
    aboutExtremeDesc = "Usa el modo everything: el filtro de compilación más agresivo del ART, fuerza la compilación AOT de literalmente todos los métodos, incluso los que el propio modo speed normalmente omite (métodos muy grandes, por ejemplo). Tarda más que el modo Completo, pero exprime el último poco de rendimiento posible.",
    optimizeNow = "Optimizar Ahora",

    globalStatus = "ESTADO GLOBAL",
    percentCompleted = { pct -> "$pct% Completado" },
    processing = "Procesando",
    paused = "Pausado",
    stopped = "Detenido",
    optimizingCount = { done, total -> "Optimizando $done de $total aplicaciones..." },
    newOptimization = "Nueva Optimización",
    pauseOptimization = "Pausar Optimización",
    startOptimization = "Iniciar Optimización",
    statusOptimized = { mode -> "Optimizado ($mode)" },
    statusSkipped = "Omitido (ya optimizado)",
    statusError = "Error al compilar",
    statusOptimizing = "Compilando...",
    statusWaiting = "En cola...",
    statusPending = "Esperando...",
    appDetailPackage = "Paquete",
    appDetailMode = "Modo usado",
    appDetailTimestamp = "Optimizado el",
    appDetailLog = "Salida del comando (pm compile)",
    appDetailNoLog = "Aún no se ha optimizado - no hay salida de comando para mostrar.",
    appDetailClose = "Cerrar",
    selectedCount = { n -> "$n seleccionado(s)" },
    cancelSelection = "Cancelar",
    optimizeSelected = { n -> "Optimizar Seleccionados ($n)" },
    addToExceptions = "Añadir a la lista de excepción",
    removeFromExceptions = "Quitar de la lista de excepción",
    excludedLabel = "No se optimizará",
    exceptionListButton = { n -> "Excepciones ($n)" },
    exceptionListTitle = "Lista de Excepción",
    exceptionListEmpty = "No hay apps en la lista de excepción.",
    removeAction = "Quitar",
    addSelectionToExceptions = "Añadir selección a excepciones",
    removeSelectedExceptions = "Quitar Seleccionados",
    exceptionSelectedCount = { n -> "$n seleccionado(s)" },
    removeSelectionFromList = "Quitar de la lista",
    restrictedAppsButton = "Apps Restringidas",
    restrictedAppsCount = { n -> "Apps Restringidas ($n)" },
    systemAppsButton = "Apps del Sistema",
    searchAppsButton = "Buscar",
    selectAllButton = "Seleccionar todo",
    deselectAllButton = "Deseleccionar todo",

    settingsTitle = "Ajustes",
    settingsSubtitle = "Ajusta las preferencias del sistema y las opciones de integración.",
    systemIntegration = "Integración del Sistema",
    shizukuStatus = "Estado de Shizuku",
    shizukuStatusDesc = "Acceso a APIs protegidas del sistema.",
    shizukuActive = "Activo",
    shizukuInactive = "Inactivo",
    shizukuAuthorize = "Autorizar",
    shizukuInstall = "Instalar",
    includeSystemApps = "Incluir apps del sistema",
    languageSection = "Idioma",
    langPortuguese = "Portugués (Brasil)",
    langEnglish = "Inglés",
    langSpanish = "Español",
    langRomanian = "Rumano",
    langFrench = "Francés",
    langChinese = "Chino",
    langJapanese = "Japonés",
    langKorean = "Coreano",
    langHindi = "Hindi",
    langPortugal = "Portugués (Portugal)",
    scheduleTitle = "Programar",
    scheduleSubtitle = "Crea grupos con las apps que quieras y programa el horario que prefieras para que se optimicen solos.",
    scheduleWarningTitle = "Atención: depuración inalámbrica",
    scheduleWarningDesc = "Si activas Shizuku por depuración inalámbrica, los horarios pueden retrasarse cuando el teléfono entra en reposo profundo (la conexión de Shizuku puede caerse). La app reintenta automáticamente cada 15 minutos. Con root o cable USB, esto no ocurre.",
    scheduleExactAlarmWarningTitle = "Se necesita permiso de alarma exacta",
    scheduleExactAlarmWarningDesc = "Para que los horarios se ejecuten en el minuto exacto (no solo cada ~15 min), Android exige un permiso extra desde la versión 12.",
    scheduleExactAlarmWarningButton = "Conceder permiso",
    scheduleGroupsSection = "Grupos",
    scheduleCreateGroupButton = "Crear grupo",
    scheduleGroupsEmpty = "Aún no hay grupos. Crea uno con el nombre que quieras para empezar.",
    scheduleGroupNamePlaceholder = "Elige un nombre para el grupo",
    scheduleAppsCount = { n -> "$n app(s)" },
    scheduleListSection = "Horarios",
    scheduleCreateButton = "Crear horario",
    scheduleNeedsGroupFirst = "Crea un grupo primero para poder programar un horario.",
    scheduleListEmpty = "Aún no hay horarios programados.",
    scheduleEveryDay = "Todos los días",
    scheduleNamePlaceholder = "Elige un nombre para este horario",
    scheduleTimeLabel = "Hora",
    scheduleDaysLabel = "Días de la semana",
    scheduleDaysHint = "Deja todo sin marcar para ejecutarlo todos los días.",
    scheduleModeLabel = "Modo de optimización",
    scheduleSecondsLabel = "Segundos",
    scheduleEnabledLabel = "Horario activado",
    scheduleSaveButton = "Guardar horario",
    scheduleHistorySection = "Historial",
    scheduleHistoryEmpty = "Aún no hay ejecuciones programadas.",
    scheduleHistoryResult = { ok, err -> if (err > 0) "$ok ok, $err error(es)" else "$ok ok" },
    scheduleClearHistoryButton = "Borrar",
    appearance = "Apariencia",
    darkMode = "Modo Oscuro",
    lightMode = "Modo Claro",
    aboutSection = "Acerca de",
    aboutShizukuTitle = "Shizuku",
    shizukuExplanation = "Permite que OtimizadorDroid ejecute operaciones avanzadas de optimización sin necesitar root directo.",
    appVersionLabel = "Versión de la aplicación",
    manageInShizukuApp = "Gestionar en la app Shizuku",
    shizukuBatteryButton = "Liberar batería para Shizuku",
    shizukuBatteryDesc = "Con depuración inalámbrica, Shizuku puede desconectarse cuando el teléfono entra en reposo profundo. Liberar también su batería ayuda a mantener la conexión.",
    languageMenuDesc = "Elige el idioma de la aplicación",
    appearanceMenuDesc = "Tema, colores y efectos visuales",
    aboutMenuDesc = "Modos de optimización, Shizuku y versión",
    backAction = "Atrás",
    liquidGlassToggle = "Efecto de Vidrio",
    liquidGlassDesc = "Fondo animado y vidrio translúcido. Desactívalo para un aspecto más simple y liviano.",
    glassOpacityLabel = { pct -> "Transparencia del vidrio: $pct%" },
    glassOpacityDesc = "Arrastra para hacer las tarjetas más transparentes (más vidrio) o más sólidas (más liviano para el teléfono).",
    addAppButton = "Añadir app",
    addAppDialogTitle = "Buscar aplicación",
    addAppSearchPlaceholder = "Buscar por nombre...",
    addAppEmpty = "No se encontraron apps.",
    refreshAppsButton = "Actualizar",
    addAppConfirmButton = { n -> "Añadir a la lista ($n)" },
    completedStatus = "Completado",
    termsSection = "Términos de Uso y Responsabilidad",
    termsMenuDesc = "Riesgos, limitaciones y responsabilidad del usuario",
    termsBody = """OtimizadorDroid realiza operaciones reales en tu sistema Android a través de Shizuku, incluyendo la recompilación de apps (pm compile) con privilegios elevados de shell. Al usar esta aplicación, reconoces que:

• Las Optimizaciones Completa y Extrema pueden tardar bastante y consumir batería/CPU durante la recompilación - la Extrema especialmente, ya que recompila literalmente todo, sin excepciones.
• Aunque Android maneja estas operaciones de forma segura, interrumpir el proceso a la mitad puede dejar la optimización de una app temporalmente incompleta (sin daño permanente).
• Excluir una app del sistema por error no afecta su funcionamiento - la exclusión solo impide la recompilación, nunca desinstala ni desactiva nada.
• Esta app no está afiliada a Google, al Android Open Source Project ni al proyecto Shizuku.
• El uso es responsabilidad exclusiva del usuario. El desarrollador no se responsabiliza por inestabilidades, lentitud temporal u otro efecto secundario derivado del uso de esta app.""",
    termsAcceptButton = "OK, entiendo y acepto",
    termsGateTitle = "Antes de empezar",
    debugLogToggle = "Registrar log de depuración",
    debugLogDesc = "Actívalo antes de reproducir un problema y desactívalo después. Luego usa \"Exportar logs\" abajo para guardar todo en un archivo .txt.",
    debugLogSection = "Log de Depuración",
    debugLogMenuDesc = "Actívalo para diagnosticar problemas y exporta el resultado",
    debugLogRecordingIndicator = "Grabando log",
    notificationPermissionTitle = "Notificaciones",
    notificationPermissionDesc = "OtimizadorDroid realmente ejecuta la optimización en segundo plano, incluso con la pantalla apagada. Para que puedas seguir el progreso, necesitamos permiso para mostrar una notificación.",
    notificationPermissionContinue = "Continuar",
    batteryOptimizationButton = "Optimización de Batería",
    batteryOptimizationDesc = "Algunos teléfonos (Xiaomi, Samsung, etc.) matan la app durante la optimización con la pantalla apagada, incluso con la notificación activa. Exceptúala aquí para que el proceso termine de forma confiable.",
    batteryOptimizationActive = "Activada",
    batteryOptimizationInactive = "Desactivada",
    batteryOptimizationActivate = "Activar",
    keepScreenOnToggle = "Mantener la pantalla encendida durante la optimización",
    keepScreenOnDesc = "La pantalla puede oscurecerse y parecer apagada después de unos segundos, solo para ahorrar batería - pero el teléfono no se bloquea ni entra en reposo profundo de verdad, así que la optimización sigue funcionando normalmente. Recomendado para teléfonos que no funcionan bien con la pantalla bloqueada. La mayoría no necesita esto.",
    keepScreenOnMenuDesc = "Evitar que la optimización se detenga con la pantalla apagada",
    screenDimDelayLabel = { s -> "Oscurecer después de $s segundos" },
    screenDimDelayDesc = "Después de ese tiempo, la pantalla se pone negra de inmediato - pero el dispositivo sigue despierto, sin bloquearse ni dormir de verdad.",
    screenDimOnlyWhileOptimizingWarning = "Atención: esta función solo funciona mientras la app está optimizando de verdad - no mantiene la pantalla encendida fuera de eso.",
    exportLogsButton = "Exportar log de depuración y error",
    openLogFolderButton = "Abrir carpeta del log",
    logsSavedMessage = { filename -> "Log guardado en $filename" },
    logsSaveFailed = "No se pudo guardar el log.",
    exportFolderDefault = "Guarda en la carpeta Download de forma predeterminada.",
    changeDownloadFolderButton = "Cambiar la carpeta de Download",
    exportFolderCustom = { name -> "Guardando en: $name" },
    exportFolderReset = "Volver a la carpeta Download predeterminada",
    privacySection = "Política de Privacidad",
    privacyMenuDesc = "Qué accede, guarda y nunca comparte la app",
    privacyBody = """POLÍTICA DE PRIVACIDAD DE OTIMIZADORDROID

1. Datos a los que accede la aplicación
OtimizadorDroid accede a la lista de aplicaciones instaladas en tu teléfono (nombre e identificador de paquete) a través del sistema Android, para armar la lista de apps que se pueden optimizar. También genera y guarda, para cada app, su estado de optimización (si ya fue compilada, cuándo, con qué modo, y el resultado en texto del comando de compilación).

2. Dónde vive esa información
Todos los datos anteriores se guardan exclusivamente en tu teléfono, en una base de datos local y en las preferencias propias de la aplicación. OtimizadorDroid no tiene servidor propio, no solicita permiso de internet y nunca envía automáticamente ninguno de estos datos fuera de tu dispositivo.

3. Log de depuración y log de errores
Al activar manualmente "Registrar log de depuración" (en Configuración), la app registra localmente, en un archivo de texto, los comandos ejecutados y sus respuestas, incluyendo los nombres de paquete de las apps optimizadas. De la misma manera, si la app se cierra inesperadamente, se guarda automáticamente un registro técnico del error en un archivo local. Estos archivos solo salen de tu teléfono si tú mismo tocas exportar y compartes el archivo con alguien - la app nunca los envía por su cuenta.

4. Compartición con terceros
OtimizadorDroid no comparte, vende ni transmite ninguno de tus datos a terceros, servidores propios o de terceros, redes publicitarias o servicios de análisis. No hay ninguna biblioteca de rastreo, publicidad o recolección de datos integrada en la app.

5. Shizuku
Para realizar la optimización, OtimizadorDroid se conecta a Shizuku, un proyecto de código abierto de terceros no afiliado al desarrollador de esta app. Esa conexión ocurre enteramente en tu propio dispositivo, sin involucrar internet, y solo sirve para que Shizuku ejecute, con el permiso que le otorgaste, el comando de optimización solicitado.

6. Permisos de la aplicación
Consultar apps instaladas (armar la lista), notificaciones (mostrar el progreso), ejecutarse en primer plano y evitar que la pantalla se apague (para que la optimización no se interrumpa), e ignorar la optimización de batería (opcional, a tu elección). La app NO solicita cámara, micrófono, contactos, ubicación, SMS, llamadas ni internet.

7. Tus derechos
Como todos los datos permanecen solo en tu teléfono, tienes control total: puedes borrar la caché/datos de la app desde la configuración de Android en cualquier momento, eliminando todo lo almacenado localmente. Desinstalar la app también elimina todos los datos.

8. Cambios
Esta política puede actualizarse si la app comienza a acceder a nuevos datos en el futuro; la versión más reciente siempre estará disponible aquí, dentro de la app.""",
    dataSafetySection = "Seguridad de los Datos",
    dataSafetyBody = """RESUMEN DE SEGURIDAD DE LOS DATOS

• Recolección de datos: OtimizadorDroid no recolecta ningún dato personal (nombre, correo, teléfono, ubicación, contactos, fotos, etc.).

• Datos procesados en el dispositivo: lista de apps instaladas y estado de optimización - procesados y guardados solo localmente, nunca enviados fuera del teléfono.

• Conexión a internet: la app no solicita permiso de internet y no puede conectarse a ningún servidor.

• Compartición con terceros: ninguna. Sin SDKs de publicidad, análisis o rastreo.

• Cifrado en tránsito: no aplica, ya que no se transmite ningún dato.

• Eliminación de datos: borrar la caché/datos de la app o desinstalarla elimina todo de inmediato.

• Logs técnicos (depuración/error): solo existen si los activas manualmente. Cuando está activo, también registra las acciones realizadas en la app (como agregar/quitar apps de la lista o de restringidas) e información de tu propio dispositivo (marca, modelo y versión de Android), solo para ayudar a diagnosticar problemas específicos de ese dispositivo. Se guarda localmente, y solo sale del dispositivo si tú mismo exportas y compartes el archivo.

Este resumen refleja exactamente el comportamiento del código de la app y puede usarse como referencia al completar la sección "Seguridad de los datos" de Google Play Console.""",
    shizukuInfoSection = "Sobre Shizuku",
    shizukuInfoBody = """QUÉ ES SHIZUKU

Shizuku es un proyecto de código abierto de terceros que permite que apps comunes realicen operaciones del sistema Android que normalmente requerirían root - como recompilar apps (el comando `pm compile`) - usando el mismo nivel de acceso que tiene tu computadora cuando se conecta por ADB.

OtimizadorDroid NO está afiliada, patrocinada ni respaldada por el proyecto Shizuku ni sus desarrolladores. Es simplemente una app que integra la API pública de Shizuku para optimizar tus apps sin necesitar que tu teléfono tenga root.

Cómo funciona en la práctica
1. Instalas la app Shizuku por separado e inicias su servicio (generalmente mediante depuración inalámbrica/ADB).
2. Otorgas manualmente permiso a OtimizadorDroid para usar Shizuku - ese permiso se puede revocar en cualquier momento, directamente desde la app de Shizuku.
3. A partir de ahí, OtimizadorDroid puede pedirle a Shizuku que ejecute el comando `pm compile` en las apps que elijas.

Esta conexión ocurre enteramente en tu dispositivo, sin internet de por medio. OtimizadorDroid solo recibe de vuelta el resultado en texto de ese comando (por ejemplo, éxito o error), nada más.

Responsabilidad
Shizuku tiene su propio código, política de privacidad y términos - recomendamos consultar directamente el proyecto Shizuku para más detalles sobre su funcionamiento interno. OtimizadorDroid solo es responsable de cómo usa la API pública de Shizuku, como se describe arriba.""",
)

val RomanianStrings = Strings(
    navHome = "Acasă",
    navOptimize = "Optimizare",
    navSchedule = "Programare",
    navSettings = "Setări",
    topBarTitle = "OtimizadorDroid",

    systemStatus = "Starea Sistemului",
    readyToOptimize = "Gata de Optimizare",
    waitingShizukuPermission = "Se așteaptă permisiunea Shizuku",
    shizukuNotFound = "Shizuku nu a fost găsit",
    shizukuDisabled = "Shizuku dezactivat",
    shizukuConnecting = "Se conectează la Shizuku...",
    appsDetected = { count -> "$count aplicații detectate" },
    grantShizukuAccess = "Acordă acces prin Shizuku",
    modeSpeedNormalTitle = "Optimizare Rapidă",
    modeSpeedNormalDesc = "Optimizare bazată pe utilizare, cu instalare rapidă și performanță echilibrată.",
    aboutSpeedNormalDesc = "Folosește modul speed-profile, implicit ART: ghidat de profilul real de utilizare al aplicației, compilează doar zonele \"fierbinți\" identificate în timp ce o folosești. Mai rapid de generat - este ceea ce Android însuși face automat în fundal.",
    modeSpeedCompleteTitle = "Optimizare Completă",
    modeSpeedCompleteDesc = "Optimizare maximă, cu timp de compilare mai mare și performanță mai bună la execuție.",
    aboutSpeedCompleteDesc = "Folosește modul speed: compilare AOT completă și agresivă, recompilează întreaga aplicație deodată (nu depinde de profilul de utilizare). Durează mai mult, dar maximizează performanța deoarece nimic nu rămâne interpretat/just-in-time ulterior.",
    modeExtremeTitle = "Optimizare Extremă",
    modeExtremeDesc = "Performanța maximă pe care Android o poate extrage - compilează absolut totul, fără excepții.",
    aboutExtremeDesc = "Folosește modul everything: cel mai agresiv filtru de compilare al ART, forțează compilarea AOT a literalmente fiecărei metode, inclusiv cele pe care modul speed le omite în mod normal (metode foarte mari, de exemplu). Durează mai mult decât modul Complet, dar stoarce ultima bucată posibilă de performanță.",
    optimizeNow = "Optimizează Acum",

    globalStatus = "STARE GLOBALĂ",
    percentCompleted = { pct -> "$pct% Finalizat" },
    processing = "Se procesează",
    paused = "Pauzat",
    stopped = "Oprit",
    optimizingCount = { done, total -> "Se optimizează $done din $total aplicații..." },
    newOptimization = "Optimizare Nouă",
    pauseOptimization = "Pauzează Optimizarea",
    startOptimization = "Începe Optimizarea",
    statusOptimized = { mode -> "Optimizat ($mode)" },
    statusSkipped = "Omis (deja optimizat)",
    statusError = "Eroare la compilare",
    statusOptimizing = "Se compilează...",
    statusWaiting = "În așteptare...",
    statusPending = "Se așteaptă...",
    appDetailPackage = "Pachet",
    appDetailMode = "Mod utilizat",
    appDetailTimestamp = "Optimizat la",
    appDetailLog = "Rezultatul comenzii (pm compile)",
    appDetailNoLog = "Nu a fost încă optimizat - nu există rezultat de afișat.",
    appDetailClose = "Închide",
    selectedCount = { n -> "$n selectat(e)" },
    cancelSelection = "Anulează",
    optimizeSelected = { n -> "Optimizează Selectate ($n)" },
    addToExceptions = "Adaugă la lista de excepții",
    removeFromExceptions = "Elimină din lista de excepții",
    excludedLabel = "Nu va fi optimizat",
    exceptionListButton = { n -> "Excepții ($n)" },
    exceptionListTitle = "Lista de Excepții",
    exceptionListEmpty = "Niciun app în lista de excepții.",
    removeAction = "Elimină",
    addSelectionToExceptions = "Adaugă selecția la excepții",
    removeSelectedExceptions = "Elimină Selectate",
    exceptionSelectedCount = { n -> "$n selectat(e)" },
    removeSelectionFromList = "Elimină din listă",
    restrictedAppsButton = "Aplicații Restricționate",
    restrictedAppsCount = { n -> "Aplicații Restricționate ($n)" },
    systemAppsButton = "Aplicații de Sistem",
    searchAppsButton = "Caută",
    selectAllButton = "Selectează tot",
    deselectAllButton = "Deselectează tot",

    settingsTitle = "Setări",
    settingsSubtitle = "Ajustează preferințele sistemului și opțiunile de integrare.",
    systemIntegration = "Integrare cu Sistemul",
    shizukuStatus = "Stare Shizuku",
    shizukuStatusDesc = "Acces la API-uri protejate ale sistemului.",
    shizukuActive = "Activ",
    shizukuInactive = "Inactiv",
    shizukuAuthorize = "Autorizează",
    shizukuInstall = "Instalează",
    includeSystemApps = "Include aplicațiile de sistem",
    languageSection = "Limbă",
    langPortuguese = "Portugheză (Brazilia)",
    langEnglish = "Engleză",
    langSpanish = "Spaniolă",
    langRomanian = "Română",
    langFrench = "Franceză",
    langChinese = "Chineză",
    langJapanese = "Japoneză",
    langKorean = "Coreeană",
    langHindi = "Hindi",
    langPortugal = "Portugheză (Portugalia)",
    scheduleTitle = "Programare",
    scheduleSubtitle = "Creează grupuri cu aplicațiile pe care le dorești și programează ora care ți se potrivește.",
    scheduleWarningTitle = "Atenție: depanare wireless",
    scheduleWarningDesc = "Dacă activezi Shizuku prin depanare wireless, programările pot întârzia când telefonul intră în somn profund (conexiunea Shizuku se poate întrerupe). Aplicația reîncearcă automat la fiecare 15 minute. Cu root sau cablu USB, acest lucru nu se întâmplă.",
    scheduleExactAlarmWarningTitle = "Este necesară permisiunea pentru alarme exacte",
    scheduleExactAlarmWarningDesc = "Pentru ca programările să ruleze exact la minutul stabilit (nu doar la fiecare ~15 min), Android solicită o permisiune suplimentară începând cu versiunea 12.",
    scheduleExactAlarmWarningButton = "Acordă permisiunea",
    scheduleGroupsSection = "Grupuri",
    scheduleCreateGroupButton = "Creează grup",
    scheduleGroupsEmpty = "Niciun grup încă. Creează unul cu numele pe care îl dorești pentru a începe.",
    scheduleGroupNamePlaceholder = "Alege un nume pentru grup",
    scheduleAppsCount = { n -> "$n aplicație/aplicații" },
    scheduleListSection = "Programări",
    scheduleCreateButton = "Creează programare",
    scheduleNeedsGroupFirst = "Creează mai întâi un grup pentru a putea programa o oră.",
    scheduleListEmpty = "Nicio programare configurată încă.",
    scheduleEveryDay = "În fiecare zi",
    scheduleNamePlaceholder = "Alege un nume pentru această programare",
    scheduleTimeLabel = "Ora",
    scheduleDaysLabel = "Zilele săptămânii",
    scheduleDaysHint = "Lasă totul nebifat pentru a rula în fiecare zi.",
    scheduleModeLabel = "Mod de optimizare",
    scheduleSecondsLabel = "Secunde",
    scheduleEnabledLabel = "Programare activată",
    scheduleSaveButton = "Salvează programarea",
    scheduleHistorySection = "Istoric",
    scheduleHistoryEmpty = "Nicio execuție programată încă.",
    scheduleHistoryResult = { ok, err -> if (err > 0) "$ok ok, $err eroare/erori" else "$ok ok" },
    scheduleClearHistoryButton = "Șterge",
    appearance = "Aspect",
    darkMode = "Mod Întunecat",
    lightMode = "Mod Luminos",
    aboutSection = "Despre",
    aboutShizukuTitle = "Shizuku",
    shizukuExplanation = "Permite ca OtimizadorDroid să ruleze operațiuni avansate de optimizare fără a necesita root direct.",
    appVersionLabel = "Versiunea aplicației",
    manageInShizukuApp = "Gestionează în aplicația Shizuku",
    shizukuBatteryButton = "Exceptează bateria pentru Shizuku",
    shizukuBatteryDesc = "Prin depanare wireless, Shizuku se poate deconecta când telefonul intră în somn profund. Exceptarea bateriei sale ajută la menținerea conexiunii.",
    languageMenuDesc = "Alege limba aplicației",
    appearanceMenuDesc = "Temă, culori și efecte vizuale",
    aboutMenuDesc = "Moduri de optimizare, Shizuku și versiune",
    backAction = "Înapoi",
    liquidGlassToggle = "Efect de Sticlă",
    liquidGlassDesc = "Fundal animat și sticlă translucidă. Dezactivează pentru un aspect mai simplu și mai ușor.",
    glassOpacityLabel = { pct -> "Transparența sticlei: $pct%" },
    glassOpacityDesc = "Trage pentru a face cardurile mai transparente (mai multă sticlă) sau mai solide (mai ușor pentru telefon).",
    addAppButton = "Adaugă aplicație",
    addAppDialogTitle = "Găsește aplicație",
    addAppSearchPlaceholder = "Caută după nume...",
    addAppEmpty = "Nicio aplicație găsită.",
    refreshAppsButton = "Actualizează",
    addAppConfirmButton = { n -> "Adaugă la listă ($n)" },
    completedStatus = "Finalizat",
    termsSection = "Termeni de Utilizare și Responsabilitate",
    termsMenuDesc = "Riscuri, limitări și responsabilitatea utilizatorului",
    termsBody = """OtimizadorDroid efectuează operațiuni reale asupra sistemului Android prin Shizuku, inclusiv recompilarea aplicațiilor (pm compile) cu privilegii shell ridicate. Prin utilizarea acestei aplicații, recunoști că:

• Optimizările Completă și Extremă pot dura mult și pot consuma baterie/procesor în timpul recompilării - Extrema în special, deoarece recompilează literalmente totul, fără excepții.
• Deși Android gestionează aceste operațiuni în siguranță, întreruperea procesului la jumătate poate lăsa optimizarea unei aplicații temporar incompletă (fără daune permanente).
• Excluderea din greșeală a unei aplicații de sistem nu îi afectează funcționarea - excluderea doar împiedică recompilarea, nu dezinstalează și nu dezactivează nimic.
• Această aplicație nu este afiliată cu Google, Android Open Source Project sau proiectul Shizuku.
• Utilizarea este responsabilitatea exclusivă a utilizatorului. Dezvoltatorul nu este responsabil pentru instabilități, încetiniri temporare sau alte efecte secundare rezultate din utilizarea acestei aplicații.""",
    termsAcceptButton = "OK, am înțeles și accept",
    termsGateTitle = "Înainte de a începe",
    debugLogToggle = "Înregistrează jurnal de depanare",
    debugLogDesc = "Activează înainte de a reproduce o problemă și dezactivează după. Apoi folosește \"Exportă jurnale\" mai jos pentru a salva totul într-un fișier .txt.",
    debugLogSection = "Jurnal de Depanare",
    debugLogMenuDesc = "Activează pentru a diagnostica probleme și exportă rezultatul",
    debugLogRecordingIndicator = "Se înregistrează jurnalul",
    notificationPermissionTitle = "Notificări",
    notificationPermissionDesc = "OtimizadorDroid rulează efectiv optimizarea în fundal, chiar și cu ecranul stins. Pentru a putea urmări progresul, avem nevoie de permisiune pentru a afișa o notificare.",
    notificationPermissionContinue = "Continuă",
    batteryOptimizationButton = "Optimizare Baterie",
    batteryOptimizationDesc = "Unele telefoane (Xiaomi, Samsung etc.) opresc aplicația în timpul optimizării cu ecranul stins, chiar și cu notificarea activă. Exceptează aici pentru ca procesul să se termine cu încredere.",
    batteryOptimizationActive = "Activată",
    batteryOptimizationInactive = "Dezactivată",
    batteryOptimizationActivate = "Activează",
    keepScreenOnToggle = "Menține ecranul aprins în timpul optimizării",
    keepScreenOnDesc = "Ecranul se poate întuneca și părea oprit după câteva secunde, doar pentru a economisi bateria - dar telefonul nu se blochează și nici nu intră cu adevărat în repaus profund, așa că optimizarea continuă normal. Recomandat pentru telefoanele care nu funcționează corect cu ecranul blocat. Majoritatea nu au nevoie de asta.",
    keepScreenOnMenuDesc = "Evită oprirea optimizării cu ecranul stins",
    screenDimDelayLabel = { s -> "Întunecă după $s secunde" },
    screenDimDelayDesc = "După acest timp, ecranul devine negru imediat - dar dispozitivul rămâne treaz, fără să se blocheze sau să adoarmă cu adevărat.",
    screenDimOnlyWhileOptimizingWarning = "Atenție: această funcție funcționează doar în timp ce aplicația optimizează efectiv - nu menține ecranul pornit în afara acestei situații.",
    exportLogsButton = "Exportă jurnal de depanare și erori",
    openLogFolderButton = "Deschide folderul jurnalului",
    logsSavedMessage = { filename -> "Jurnal salvat in $filename" },
    logsSaveFailed = "Nu s-a putut salva jurnalul.",
    exportFolderDefault = "Salvează implicit in folderul Download.",
    changeDownloadFolderButton = "Schimbă folderul Download",
    exportFolderCustom = { name -> "Salvare in: $name" },
    exportFolderReset = "Revino la folderul Download implicit",
    privacySection = "Politica de Confidențialitate",
    privacyMenuDesc = "Ce accesează, salvează și nu partajează niciodată aplicația",
    privacyBody = """POLITICA DE CONFIDENȚIALITATE OTIMIZADORDROID

1. Datele la care aplicația are acces
OtimizadorDroid accesează lista aplicațiilor instalate pe telefonul tău (nume și identificator de pachet) prin sistemul Android, pentru a construi lista aplicațiilor care pot fi optimizate. De asemenea, generează și stochează, pentru fiecare aplicație, starea sa de optimizare (dacă a fost compilată, când, cu ce mod, și rezultatul text al comenzii de compilare).

2. Unde se află aceste date
Toate datele de mai sus sunt stocate exclusiv pe telefonul tău, într-o bază de date locală și în preferințele proprii ale aplicației. OtimizadorDroid nu are server propriu, nu solicită permisiunea de internet și nu trimite niciodată automat aceste date în afara dispozitivului tău.

3. Jurnal de depanare și jurnal de erori
Activarea manuală a opțiunii "Înregistrează jurnal de depanare" (din Setări) face ca aplicația să înregistreze local, într-un fișier text, comenzile executate și răspunsurile lor, inclusiv numele pachetelor aplicațiilor optimizate. În mod similar, dacă aplicația se blochează, o înregistrare tehnică a erorii este salvată automat într-un fișier local. Aceste fișiere părăsesc telefonul tău doar dacă tu însuți apeși pe export și distribui fișierul cuiva - aplicația nu le trimite niciodată singură.

4. Partajarea cu terți
OtimizadorDroid nu partajează, nu vinde și nu transmite niciunul dintre datele tale către terți, servere proprii sau ale unor terți, rețele publicitare sau servicii de analiză. Nu există nicio bibliotecă de urmărire, publicitate sau colectare de date integrată în aplicație.

5. Shizuku
Pentru a efectua optimizarea, OtimizadorDroid se conectează la Shizuku, un proiect open-source terț, neafiliat dezvoltatorului acestei aplicații. Această conexiune are loc în întregime pe propriul tău dispozitiv, fără a implica internetul, și servește doar pentru a permite Shizuku să execute, cu permisiunea pe care i-ai acordat-o, comanda de optimizare solicitată.

6. Permisiunile aplicației
Interogarea aplicațiilor instalate (construirea listei), notificări (afișarea progresului), rularea în prim-plan și împiedicarea ecranului de a adormi (astfel încât optimizarea să nu fie întreruptă) și ignorarea optimizării bateriei (opțional, la alegerea ta). Aplicația NU solicită cameră, microfon, contacte, locație, SMS, apeluri sau internet.

7. Drepturile tale
Deoarece toate datele rămân doar pe telefonul tău, ai control total: poți șterge memoria cache/datele aplicației prin setările Android în orice moment, ștergând tot ce este stocat local. Dezinstalarea aplicației elimină și toate datele.

8. Modificări
Această politică poate fi actualizată dacă aplicația începe să acceseze date noi în viitor; cea mai recentă versiune va fi întotdeauna disponibilă aici, în aplicație.""",
    dataSafetySection = "Siguranța Datelor",
    dataSafetyBody = """REZUMATUL SIGURANȚEI DATELOR

• Colectarea datelor: OtimizadorDroid nu colectează date personale (nume, e-mail, telefon, locație, contacte, fotografii etc.).

• Date procesate pe dispozitiv: lista aplicațiilor instalate și starea de optimizare - procesate și stocate doar local, niciodată trimise în afara telefonului.

• Conexiune la internet: aplicația nu solicită permisiunea de internet și nu se poate conecta la niciun server.

• Partajare cu terți: niciuna. Fără SDK-uri de publicitate, analiză sau urmărire.

• Criptare în tranzit: nu se aplică, deoarece nu se transmit date.

• Ștergerea datelor: ștergerea memoriei cache/datelor aplicației sau dezinstalarea acesteia elimină totul imediat.

• Jurnale tehnice (depanare/eroare): există doar dacă le activezi manual. Când sunt active, se înregistrează și acțiunile efectuate în aplicație (precum adăugarea/eliminarea aplicațiilor din listă sau din cele restricționate) și informații despre propriul dispozitiv (marcă, model și versiune Android), doar pentru a ajuta la diagnosticarea problemelor specifice acelui dispozitiv. Rămân salvate local și părăsesc dispozitivul doar dacă tu însuți exporți și distribui fișierul.

Acest rezumat reflectă exact comportamentul codului aplicației și poate fi folosit ca referință la completarea secțiunii "Siguranța datelor" din Google Play Console.""",
    shizukuInfoSection = "Despre Shizuku",
    shizukuInfoBody = """CE ESTE SHIZUKU

Shizuku este un proiect open-source terț care permite aplicațiilor obișnuite să efectueze operațiuni de sistem Android care în mod normal ar necesita root - cum ar fi recompilarea aplicațiilor (comanda `pm compile`) - folosind același nivel de acces pe care îl are computerul tău atunci când este conectat prin ADB.

OtimizadorDroid NU este afiliată, sponsorizată sau susținută de proiectul Shizuku sau de dezvoltatorii săi. Este pur și simplu o aplicație care integrează API-ul public al Shizuku pentru a-ți optimiza aplicațiile fără a necesita ca telefonul tău să aibă root.

Cum funcționează în practică
1. Instalezi separat aplicația Shizuku și îi pornești serviciul (de obicei prin depanare wireless/ADB).
2. Acorzi manual OtimizadorDroid permisiunea de a folosi Shizuku - această permisiune poate fi revocată oricând, direct din aplicația Shizuku.
3. Din acel moment, OtimizadorDroid poate cere Shizuku să ruleze comanda `pm compile` pe aplicațiile pe care le alegi.

Această conexiune are loc în întregime pe dispozitivul tău, fără a implica internetul. OtimizadorDroid primește înapoi doar rezultatul text al acelei comenzi (de exemplu, succes sau eroare), nimic mai mult.

Responsabilitate
Shizuku are propriul cod, politică de confidențialitate și termeni - recomandăm să consulți direct proiectul Shizuku pentru detalii despre funcționarea sa internă. OtimizadorDroid este responsabilă doar pentru modul în care folosește API-ul public al Shizuku, așa cum este descris mai sus.""",
)

val FrenchStrings = Strings(
    navHome = "Accueil",
    navOptimize = "Optimiser",
    navSchedule = "Planifier",
    navSettings = "Paramètres",
    topBarTitle = "Droid Optimizer",

    systemStatus = "État du Système",
    readyToOptimize = "Prêt à optimiser",
    waitingShizukuPermission = "En attente de l'autorisation Shizuku",
    shizukuNotFound = "Shizuku introuvable",
    shizukuDisabled = "Shizuku désactivé",
    shizukuConnecting = "Connexion à Shizuku...",
    appsDetected = { count -> "$count applications détectées" },
    grantShizukuAccess = "Autoriser l'accès via Shizuku",
    modeSpeedNormalTitle = "Optimisation Rapide",
    modeSpeedNormalDesc = "Optimisation basée sur l'usage, configuration rapide et performance équilibrée.",
    aboutSpeedNormalDesc = "Utilise le mode speed-profile par défaut d'ART : guidé par le profil d'usage réel de l'app, ne compile que les portions \"actives\" identifiées pendant l'utilisation. Plus rapide à générer - c'est ce qu'Android fait déjà lui-même en arrière-plan normalement.",
    modeSpeedCompleteTitle = "Optimisation Complète",
    modeSpeedCompleteDesc = "Optimisation maximale, avec un temps de compilation plus long et de meilleures performances.",
    aboutSpeedCompleteDesc = "Utilise le mode speed : compilation AOT complète et agressive, recompile toute l'application en une fois (indépendant du profil d'usage). Prend plus de temps, mais maximise les performances car rien ne reste interprété/just-in-time ensuite.",
    modeExtremeTitle = "Optimisation Extrême",
    modeExtremeDesc = "Le maximum de performance qu'Android peut extraire - compile absolument tout, sans exception.",
    aboutExtremeDesc = "Utilise le mode everything : le filtre de compilation le plus agressif de l'ART, forçant la compilation AOT de littéralement toutes les méthodes, y compris celles que le mode speed lui-même ignore normalement (méthodes très volumineuses, par exemple). Prend plus de temps que le mode Complet, mais extrait le dernier peu de performance possible.",
    optimizeNow = "Optimiser Maintenant",

    globalStatus = "STATUT GLOBAL",
    percentCompleted = { pct -> "$pct% Terminé" },
    processing = "En cours",
    paused = "En pause",
    stopped = "Arrêté",
    optimizingCount = { done, total -> "Optimisation de $done sur $total applications..." },
    newOptimization = "Nouvelle Optimisation",
    pauseOptimization = "Suspendre l'Optimisation",
    startOptimization = "Démarrer l'Optimisation",
    statusOptimized = { mode -> "Optimisé ($mode)" },
    statusSkipped = "Ignoré (déjà optimisé)",
    statusError = "Erreur de compilation",
    statusOptimizing = "Compilation...",
    statusWaiting = "En file d'attente...",
    statusPending = "En attente...",
    appDetailPackage = "Paquet",
    appDetailMode = "Mode utilisé",
    appDetailTimestamp = "Optimisé le",
    appDetailLog = "Résultat de la commande (pm compile)",
    appDetailNoLog = "Pas encore optimisé - aucun résultat à afficher.",
    appDetailClose = "Fermer",
    selectedCount = { n -> "$n sélectionné(s)" },
    cancelSelection = "Annuler",
    optimizeSelected = { n -> "Optimiser la Sélection ($n)" },
    addToExceptions = "Ajouter à la liste d'exceptions",
    removeFromExceptions = "Retirer de la liste d'exceptions",
    excludedLabel = "Ne sera pas optimisé",
    exceptionListButton = { n -> "Exceptions ($n)" },
    exceptionListTitle = "Liste d'Exceptions",
    exceptionListEmpty = "Aucune application dans la liste d'exceptions.",
    removeAction = "Retirer",
    addSelectionToExceptions = "Ajouter la sélection aux exceptions",
    removeSelectedExceptions = "Retirer la Sélection",
    exceptionSelectedCount = { n -> "$n sélectionné(s)" },
    removeSelectionFromList = "Retirer de la liste",
    restrictedAppsButton = "Applications Restreintes",
    restrictedAppsCount = { n -> "Applications Restreintes ($n)" },
    systemAppsButton = "Applications Système",
    searchAppsButton = "Rechercher",
    selectAllButton = "Tout sélectionner",
    deselectAllButton = "Tout désélectionner",

    settingsTitle = "Paramètres",
    settingsSubtitle = "Ajustez les préférences système et les options d'intégration.",
    systemIntegration = "Intégration Système",
    shizukuStatus = "Statut de Shizuku",
    shizukuStatusDesc = "Accès aux API système protégées.",
    shizukuActive = "Actif",
    shizukuInactive = "Inactif",
    shizukuAuthorize = "Autoriser",
    shizukuInstall = "Installer",
    includeSystemApps = "Inclure les applications système",
    languageSection = "Langue",
    langPortuguese = "Portugais (Brésil)",
    langEnglish = "Anglais",
    langSpanish = "Espagnol",
    langRomanian = "Roumain",
    langFrench = "Français",
    langChinese = "Chinois",
    langJapanese = "Japonais",
    langKorean = "Coréen",
    langHindi = "Hindi",
    langPortugal = "Portugais (Portugal)",
    scheduleTitle = "Planifier",
    scheduleSubtitle = "Créez des groupes avec les applications de votre choix et programmez l'horaire qui vous convient.",
    scheduleWarningTitle = "Attention : débogage sans fil",
    scheduleWarningDesc = "Si vous activez Shizuku via le débogage sans fil, les horaires peuvent être retardés lorsque le téléphone entre en veille profonde (la connexion de Shizuku peut se couper). L'application réessaie automatiquement toutes les 15 minutes. Avec root ou un câble USB, cela n'arrive pas.",
    scheduleExactAlarmWarningTitle = "Autorisation d'alarme exacte requise",
    scheduleExactAlarmWarningDesc = "Pour que les horaires s'exécutent à la minute exacte (pas seulement toutes les ~15 min), Android exige une autorisation supplémentaire depuis la version 12.",
    scheduleExactAlarmWarningButton = "Accorder l'autorisation",
    scheduleGroupsSection = "Groupes",
    scheduleCreateGroupButton = "Créer un groupe",
    scheduleGroupsEmpty = "Aucun groupe pour l'instant. Créez-en un avec le nom de votre choix pour commencer.",
    scheduleGroupNamePlaceholder = "Choisissez un nom pour le groupe",
    scheduleAppsCount = { n -> "$n application(s)" },
    scheduleListSection = "Horaires",
    scheduleCreateButton = "Créer un horaire",
    scheduleNeedsGroupFirst = "Créez d'abord un groupe pour pouvoir planifier un horaire.",
    scheduleListEmpty = "Aucun horaire configuré pour l'instant.",
    scheduleEveryDay = "Tous les jours",
    scheduleNamePlaceholder = "Choisissez un nom pour cet horaire",
    scheduleTimeLabel = "Heure",
    scheduleDaysLabel = "Jours de la semaine",
    scheduleDaysHint = "Laissez tout décoché pour exécuter tous les jours.",
    scheduleModeLabel = "Mode d'optimisation",
    scheduleSecondsLabel = "Secondes",
    scheduleEnabledLabel = "Horaire activé",
    scheduleSaveButton = "Enregistrer l'horaire",
    scheduleHistorySection = "Historique",
    scheduleHistoryEmpty = "Aucune exécution programmée pour l'instant.",
    scheduleHistoryResult = { ok, err -> if (err > 0) "$ok ok, $err erreur(s)" else "$ok ok" },
    scheduleClearHistoryButton = "Effacer",
    appearance = "Apparence",
    darkMode = "Mode Sombre",
    lightMode = "Mode Clair",
    aboutSection = "À propos",
    aboutShizukuTitle = "Shizuku",
    shizukuExplanation = "Permet à OtimizadorDroid d'exécuter des opérations d'optimisation avancées sans avoir besoin du root direct.",
    appVersionLabel = "Version de l'application",
    manageInShizukuApp = "Gérer dans l'application Shizuku",
    shizukuBatteryButton = "Exempter Shizuku de l'optimisation de la batterie",
    shizukuBatteryDesc = "En débogage sans fil, Shizuku peut se déconnecter lorsque le téléphone entre en veille profonde. L'exempter aussi de l'optimisation de la batterie aide à maintenir la connexion.",
    languageMenuDesc = "Choisir la langue de l'application",
    appearanceMenuDesc = "Thème, couleurs et effets visuels",
    aboutMenuDesc = "Modes d'optimisation, Shizuku et version",
    backAction = "Retour",
    liquidGlassToggle = "Effet Verre",
    liquidGlassDesc = "Fond animé et verre translucide. Désactivez pour un aspect plus simple et léger.",
    glassOpacityLabel = { pct -> "Transparence du verre : $pct%" },
    glassOpacityDesc = "Faites glisser pour rendre les cartes plus transparentes (plus de verre) ou plus solides (plus léger pour le téléphone).",
    addAppButton = "Ajouter une app",
    addAppDialogTitle = "Trouver une application",
    addAppSearchPlaceholder = "Rechercher par nom...",
    addAppEmpty = "Aucune application trouvée.",
    refreshAppsButton = "Actualiser",
    addAppConfirmButton = { n -> "Ajouter à la liste ($n)" },
    completedStatus = "Terminé",
    termsSection = "Conditions d'Utilisation et Responsabilité",
    termsMenuDesc = "Risques, limitations et responsabilité de l'utilisateur",
    termsBody = """OtimizadorDroid effectue de véritables opérations sur votre système Android via Shizuku, y compris la recompilation d'applications (pm compile) avec des privilèges shell élevés. En utilisant cette application, vous reconnaissez que :

• Les optimisations Complète et Extrême peuvent prendre du temps et utiliser la batterie/le processeur pendant la recompilation - l'Extrême en particulier, car elle recompile littéralement tout, sans exception.
• Bien qu'Android gère ces opérations en toute sécurité, interrompre le processus en cours de route peut laisser l'optimisation d'une application temporairement incomplète (aucun dommage permanent).
• Exclure une application système par erreur n'affecte pas son fonctionnement - l'exclusion empêche seulement la recompilation, elle ne désinstalle ni ne désactive jamais rien.
• Cette application n'est affiliée ni à Google, ni à l'Android Open Source Project, ni au projet Shizuku.
• L'utilisation se fait entièrement sous votre propre responsabilité. Le développeur n'est pas responsable des instabilités, ralentissements temporaires ou autres effets secondaires résultant de l'utilisation de cette application.""",
    termsAcceptButton = "OK, je comprends et j'accepte",
    termsGateTitle = "Avant de commencer",
    debugLogToggle = "Enregistrer le journal de débogage",
    debugLogDesc = "Activez avant de reproduire un problème et désactivez après. Utilisez ensuite \"Exporter les journaux\" ci-dessous pour tout sauvegarder dans un fichier .txt.",
    debugLogSection = "Journal de Débogage",
    debugLogMenuDesc = "Activez pour diagnostiquer des problèmes et exportez le résultat",
    debugLogRecordingIndicator = "Enregistrement du journal",
    notificationPermissionTitle = "Notifications",
    notificationPermissionDesc = "OtimizadorDroid exécute réellement l'optimisation en arrière-plan, même écran éteint. Pour vous permettre de suivre sa progression, nous avons besoin de l'autorisation d'afficher une notification.",
    notificationPermissionContinue = "Continuer",
    batteryOptimizationButton = "Optimisation de la Batterie",
    batteryOptimizationDesc = "Certains téléphones (Xiaomi, Samsung, etc.) arrêtent l'application pendant l'optimisation écran éteint, même avec la notification active. Exemptez-la ici pour que le processus se termine de manière fiable.",
    batteryOptimizationActive = "Activée",
    batteryOptimizationInactive = "Désactivée",
    batteryOptimizationActivate = "Activer",
    keepScreenOnToggle = "Garder l'écran allumé pendant l'optimisation",
    keepScreenOnDesc = "L'écran peut s'assombrir et paraître éteint après quelques secondes, juste pour économiser la batterie - mais le téléphone ne se verrouille pas et n'entre pas vraiment en veille profonde, donc l'optimisation continue normalement. Recommandé pour les téléphones qui ne fonctionnent pas correctement avec l'écran verrouillé. La plupart n'en ont pas besoin.",
    keepScreenOnMenuDesc = "Éviter que l'optimisation s'arrête avec l'écran éteint",
    screenDimDelayLabel = { s -> "Assombrir après $s secondes" },
    screenDimDelayDesc = "Après ce délai, l'écran devient noir immédiatement - mais l'appareil reste éveillé, sans se verrouiller ni s'endormir vraiment.",
    screenDimOnlyWhileOptimizingWarning = "Attention : cette fonctionnalité ne fonctionne que pendant que l'application optimise réellement - elle ne garde pas l'écran allumé en dehors de ça.",
    exportLogsButton = "Exporter le journal de débogage et d'erreurs",
    openLogFolderButton = "Ouvrir le dossier du journal",
    logsSavedMessage = { filename -> "Journal enregistré sous $filename" },
    logsSaveFailed = "Impossible d'enregistrer le journal.",
    exportFolderDefault = "Enregistre dans le dossier Téléchargements par défaut.",
    changeDownloadFolderButton = "Changer le dossier de Téléchargements",
    exportFolderCustom = { name -> "Enregistrement dans : $name" },
    exportFolderReset = "Revenir au dossier Téléchargements par défaut",
    privacySection = "Politique de Confidentialité",
    privacyMenuDesc = "Ce que l'application accède, stocke et ne partage jamais",
    privacyBody = """POLITIQUE DE CONFIDENTIALITÉ D'OTIMIZADORDROID

1. Données auxquelles l'application accède
OtimizadorDroid accède à la liste des applications installées sur votre téléphone (nom et identifiant de paquet) via le système Android, afin de construire la liste des applications pouvant être optimisées. Il génère et stocke également, pour chaque application, son statut d'optimisation (si elle a été compilée, quand, avec quel mode, et le résultat texte de la commande de compilation).

2. Où vivent ces données
Toutes les données ci-dessus sont stockées exclusivement sur votre téléphone, dans une base de données locale et dans les préférences propres de l'application. OtimizadorDroid n'a pas de serveur, ne demande pas la permission internet, et n'envoie jamais automatiquement ces données hors de votre appareil.

3. Journal de débogage et journal d'erreurs
Activer manuellement \"Enregistrer le journal de débogage\" (dans Paramètres) fait que l'application enregistre localement, dans un fichier texte, les commandes exécutées et leurs réponses, y compris les noms de paquets des applications optimisées. De même, si l'application plante, un enregistrement technique de l'erreur est sauvegardé automatiquement dans un fichier local. Ces fichiers ne quittent votre téléphone que si vous appuyez personnellement sur exporter et partagez le fichier avec quelqu'un - l'application ne les envoie jamais d'elle-même.

4. Partage avec des tiers
OtimizadorDroid ne partage, ne vend ni ne transmet aucune de vos données à des tiers, serveurs propres ou tiers, réseaux publicitaires ou services d'analyse. Il n'y a aucune bibliothèque de suivi, de publicité ou de collecte de données intégrée dans l'application.

5. Shizuku
Pour effectuer l'optimisation, OtimizadorDroid se connecte à Shizuku, un projet open-source tiers non affilié au développeur de cette application. Cette connexion se fait entièrement sur votre propre appareil, sans internet, et sert uniquement à permettre à Shizuku d'exécuter, avec la permission que vous lui avez accordée, la commande d'optimisation demandée.

6. Autorisations de l'application
Consulter les applications installées (construire la liste), notifications (afficher la progression), s'exécuter au premier plan et empêcher l'écran de se mettre en veille (pour que l'optimisation ne soit pas interrompue), et ignorer l'optimisation de la batterie (facultatif, à votre choix). L'application NE demande PAS l'appareil photo, le microphone, les contacts, la localisation, les SMS, les appels ou internet.

7. Vos droits
Comme toutes les données restent uniquement sur votre téléphone, vous avez un contrôle total : vous pouvez effacer le cache/les données de l'application via les paramètres Android à tout moment, effaçant tout ce qui est stocké localement. Désinstaller l'application supprime également toutes les données.

8. Modifications
Cette politique peut être mise à jour si l'application commence à accéder à de nouvelles données à l'avenir ; la dernière version sera toujours disponible ici, dans l'application.""",
    dataSafetySection = "Sécurité des Données",
    dataSafetyBody = """RÉSUMÉ DE LA SÉCURITÉ DES DONNÉES

• Collecte de données : OtimizadorDroid ne collecte aucune donnée personnelle (nom, e-mail, téléphone, localisation, contacts, photos, etc.).

• Données traitées sur l'appareil : liste des applications installées et statut d'optimisation - traitées et stockées uniquement localement, jamais envoyées hors du téléphone.

• Connexion internet : l'application ne demande pas la permission internet et ne peut se connecter à aucun serveur.

• Partage avec des tiers : aucun. Pas de SDK publicitaire, d'analyse ou de suivi.

• Chiffrement en transit : non applicable, puisqu'aucune donnée n'est transmise.

• Suppression des données : effacer le cache/les données de l'application ou la désinstaller supprime tout immédiatement.

• Journaux techniques (débogage/erreur) : n'existent que si vous les activez manuellement. Une fois activés, ils enregistrent aussi les actions effectuées dans l'application (comme ajouter/retirer des apps de la liste ou des restreintes) et les informations de votre propre appareil (marque, modèle et version d'Android), uniquement pour aider à diagnostiquer des problèmes spécifiques à cet appareil. Restent enregistrés localement, et ne quittent l'appareil que si vous exportez et partagez personnellement le fichier.

Ce résumé reflète exactement le comportement du code de l'application et peut être utilisé comme référence pour remplir la section \"Sécurité des données\" de la Google Play Console.""",
    shizukuInfoSection = "À propos de Shizuku",
    shizukuInfoBody = """CE QU'EST SHIZUKU

Shizuku est un projet tiers open-source qui permet aux applications ordinaires d'effectuer des opérations système Android qui nécessiteraient normalement le root - comme recompiler des applications (la commande `pm compile`) - en utilisant le même niveau d'accès que votre ordinateur a lorsqu'il est connecté via ADB.

OtimizadorDroid N'EST PAS affilié, sponsorisé ou approuvé par le projet Shizuku ou ses développeurs. C'est simplement une application qui intègre l'API publique de Shizuku pour optimiser vos applications sans nécessiter que votre téléphone soit rooté.

Comment cela fonctionne en pratique
1. Vous installez l'application Shizuku séparément et démarrez son service (généralement via le débogage sans fil/ADB).
2. Vous accordez manuellement à OtimizadorDroid l'autorisation d'utiliser Shizuku - cette autorisation peut être révoquée à tout moment, directement depuis l'application Shizuku.
3. À partir de là, OtimizadorDroid peut demander à Shizuku d'exécuter la commande `pm compile` sur les applications que vous choisissez.

Cette connexion se fait entièrement sur votre appareil, sans internet. OtimizadorDroid ne récupère que le résultat texte de cette commande (par exemple succès ou erreur), rien de plus.

Responsabilité
Shizuku a son propre code, sa politique de confidentialité et ses conditions - nous recommandons de consulter directement le projet Shizuku pour les détails de son fonctionnement interne. OtimizadorDroid n'est responsable que de la façon dont il utilise l'API publique de Shizuku, comme décrit ci-dessus.""",
)

val ChineseStrings = Strings(
    navHome = "首页",
    navOptimize = "优化",
    navSchedule = "排程",
    navSettings = "设置",
    topBarTitle = "Droid Optimizer",

    systemStatus = "系统状态",
    readyToOptimize = "准备优化",
    waitingShizukuPermission = "等待 Shizuku 权限",
    shizukuNotFound = "未找到 Shizuku",
    shizukuDisabled = "Shizuku 已禁用",
    shizukuConnecting = "正在连接 Shizuku...",
    appsDetected = { count -> "检测到 $count 个应用" },
    grantShizukuAccess = "通过 Shizuku 授权访问",
    modeSpeedNormalTitle = "快速优化",
    modeSpeedNormalDesc = "基于使用情况的优化，设置快速，性能均衡。",
    aboutSpeedNormalDesc = "使用 ART 默认的 speed-profile 模式：根据应用的实际使用情况，只编译使用中识别出的\"热点\"代码。生成速度更快 - 这本来就是 Android 系统在后台自动执行的操作。",
    modeSpeedCompleteTitle = "完整优化",
    modeSpeedCompleteDesc = "最大化优化，编译时间更长，运行性能更好。",
    aboutSpeedCompleteDesc = "使用 speed 模式：完整、彻底的 AOT 编译，一次性重新编译整个应用（不依赖使用配置文件）。耗时更长，但由于之后不再需要解释执行/即时编译，性能得到最大化。",
    modeExtremeTitle = "极限优化",
    modeExtremeDesc = "Android 能榨取的最大性能 - 毫无例外地编译一切。",
    aboutExtremeDesc = "使用 everything 模式：ART 中最激进的编译过滤器，强制对几乎所有方法进行 AOT 编译，包括 speed 模式通常会跳过的方法（例如非常大的方法）。比完整模式耗时更长，但能榨取最后一点可能的性能。",
    optimizeNow = "立即优化",

    globalStatus = "全局状态",
    percentCompleted = { pct -> "已完成 $pct%" },
    processing = "处理中",
    paused = "已暂停",
    stopped = "已停止",
    optimizingCount = { done, total -> "正在优化第 $done / $total 个应用..." },
    newOptimization = "新的优化",
    pauseOptimization = "暂停优化",
    startOptimization = "开始优化",
    statusOptimized = { mode -> "已优化（$mode）" },
    statusSkipped = "已跳过（已优化）",
    statusError = "编译错误",
    statusOptimizing = "编译中...",
    statusWaiting = "排队中...",
    statusPending = "等待中...",
    appDetailPackage = "软件包",
    appDetailMode = "使用的模式",
    appDetailTimestamp = "优化时间",
    appDetailLog = "命令输出（pm compile）",
    appDetailNoLog = "尚未优化 - 没有可显示的命令输出。",
    appDetailClose = "关闭",
    selectedCount = { n -> "已选择 $n 个" },
    cancelSelection = "取消",
    optimizeSelected = { n -> "优化所选（$n）" },
    addToExceptions = "添加到例外列表",
    removeFromExceptions = "从例外列表中移除",
    excludedLabel = "不会被优化",
    exceptionListButton = { n -> "例外（$n）" },
    exceptionListTitle = "例外列表",
    exceptionListEmpty = "例外列表中没有应用。",
    removeAction = "移除",
    addSelectionToExceptions = "将所选添加到例外",
    removeSelectedExceptions = "移除所选",
    exceptionSelectedCount = { n -> "已选择 $n 个" },
    removeSelectionFromList = "从列表中移除",
    restrictedAppsButton = "受限应用",
    restrictedAppsCount = { n -> "受限应用（$n）" },
    systemAppsButton = "系统应用",
    searchAppsButton = "搜索",
    selectAllButton = "全选",
    deselectAllButton = "取消全选",

    settingsTitle = "设置",
    settingsSubtitle = "调整系统偏好和集成选项。",
    systemIntegration = "系统集成",
    shizukuStatus = "Shizuku 状态",
    shizukuStatusDesc = "访问受保护的系统 API。",
    shizukuActive = "已启用",
    shizukuInactive = "未启用",
    shizukuAuthorize = "授权",
    shizukuInstall = "安装",
    includeSystemApps = "包含系统应用",
    languageSection = "语言",
    langPortuguese = "葡萄牙语（巴西）",
    langEnglish = "英语",
    langSpanish = "西班牙语",
    langRomanian = "罗马尼亚语",
    langFrench = "法语",
    langChinese = "中文",
    langJapanese = "日语",
    langKorean = "韩语",
    langHindi = "印地语",
    langPortugal = "葡萄牙语（葡萄牙）",
    scheduleTitle = "排程",
    scheduleSubtitle = "创建您想要的应用分组，并设置您喜欢的时间，让它们自动优化。",
    scheduleWarningTitle = "注意：无线调试",
    scheduleWarningDesc = "如果您通过无线调试激活 Shizuku，手机深度休眠时排程可能会延迟执行（Shizuku 的连接可能会断开）。应用会每 15 分钟自动重试一次。使用 root 或 USB 数据线则不会出现此问题。",
    scheduleExactAlarmWarningTitle = "需要精确闹钟权限",
    scheduleExactAlarmWarningDesc = "要让排程在精确的分钟执行（而不仅仅是每约15分钟检查一次），Android 12 及以上版本需要额外授予权限。",
    scheduleExactAlarmWarningButton = "授予权限",
    scheduleGroupsSection = "分组",
    scheduleCreateGroupButton = "创建分组",
    scheduleGroupsEmpty = "还没有分组。创建一个您想要的分组名称即可开始。",
    scheduleGroupNamePlaceholder = "为分组选择一个名称",
    scheduleAppsCount = { n -> "$n 个应用" },
    scheduleListSection = "排程列表",
    scheduleCreateButton = "创建排程",
    scheduleNeedsGroupFirst = "请先创建一个分组，然后才能设置排程时间。",
    scheduleListEmpty = "还没有设置任何排程。",
    scheduleEveryDay = "每天",
    scheduleNamePlaceholder = "为此排程选择一个名称",
    scheduleTimeLabel = "时间",
    scheduleDaysLabel = "星期几",
    scheduleDaysHint = "全部不选则每天都执行。",
    scheduleModeLabel = "优化模式",
    scheduleSecondsLabel = "秒",
    scheduleEnabledLabel = "启用排程",
    scheduleSaveButton = "保存排程",
    scheduleHistorySection = "历史记录",
    scheduleHistoryEmpty = "还没有执行过的排程。",
    scheduleHistoryResult = { ok, err -> if (err > 0) "$ok 成功，$err 个错误" else "$ok 成功" },
    scheduleClearHistoryButton = "清除",
    appearance = "外观",
    darkMode = "深色模式",
    lightMode = "浅色模式",
    aboutSection = "关于",
    aboutShizukuTitle = "Shizuku",
    shizukuExplanation = "让 OtimizadorDroid 无需直接 root 即可执行高级优化操作。",
    appVersionLabel = "应用版本",
    manageInShizukuApp = "在 Shizuku 应用中管理",
    shizukuBatteryButton = "为 Shizuku 豁免电池优化",
    shizukuBatteryDesc = "在无线调试模式下，手机深度休眠时 Shizuku 可能会断开连接。为它也豁免电池优化有助于保持连接。",
    languageMenuDesc = "选择应用语言",
    appearanceMenuDesc = "主题、颜色和视觉效果",
    aboutMenuDesc = "优化模式、Shizuku 和版本信息",
    backAction = "返回",
    liquidGlassToggle = "玻璃效果",
    liquidGlassDesc = "动态背景和半透明玻璃效果。关闭后界面更简洁、更轻量。",
    glassOpacityLabel = { pct -> "玻璃透明度：$pct%" },
    glassOpacityDesc = "拖动以使卡片更透明（更像玻璃）或更实心（手机负担更轻）。",
    addAppButton = "添加应用",
    addAppDialogTitle = "查找应用",
    addAppSearchPlaceholder = "按名称搜索...",
    addAppEmpty = "未找到应用。",
    refreshAppsButton = "刷新",
    addAppConfirmButton = { n -> "添加到列表（$n）" },
    completedStatus = "已完成",
    termsSection = "使用条款与责任声明",
    termsMenuDesc = "风险、限制和用户责任",
    termsBody = """OtimizadorDroid 通过 Shizuku 在您的 Android 系统上执行真实操作，包括以提升的 shell 权限重新编译应用（pm compile）。使用本应用即表示您确认：

• 完整优化和极限优化都可能需要较长时间，并在重新编译期间占用电池/CPU 资源 - 极限优化尤其如此，因为它会毫无例外地重新编译一切。
• 尽管 Android 会安全地处理这些操作，但中途中断进程可能会使某个应用的优化暂时处于不完整状态（不会造成永久性损坏）。
• 误将系统应用排除不会影响其正常运行 - 排除只是阻止重新编译，绝不会卸载或禁用任何内容。
• 本应用与 Google、Android 开源项目（AOSP）或 Shizuku 项目均无任何关联。
• 使用本应用完全由您自行承担责任。开发者对因使用本应用而产生的任何不稳定、暂时性变慢或其他副作用不承担责任。""",
    termsAcceptButton = "好的，我理解并接受",
    termsGateTitle = "开始之前",
    debugLogToggle = "记录调试日志",
    debugLogDesc = "在重现问题之前开启，之后关闭。然后使用下方的\"导出日志\"将所有内容保存为 .txt 文件。",
    debugLogSection = "调试日志",
    debugLogMenuDesc = "开启以诊断问题并导出结果",
    debugLogRecordingIndicator = "正在记录日志",
    notificationPermissionTitle = "通知",
    notificationPermissionDesc = "OtimizadorDroid 会真正地在后台运行优化，即使屏幕关闭也是如此。为了让您能跟踪进度，我们需要显示通知的权限。",
    notificationPermissionContinue = "继续",
    batteryOptimizationButton = "电池优化",
    batteryOptimizationDesc = "一些手机（小米、三星等）会在屏幕关闭时终止正在优化的应用，即使通知处于活动状态。请在此豁免，以便优化能够可靠地完成。",
    batteryOptimizationActive = "已启用",
    batteryOptimizationInactive = "未启用",
    batteryOptimizationActivate = "启用",
    keepScreenOnToggle = "优化时保持屏幕常亮",
    keepScreenOnDesc = "屏幕可能会在几秒后变暗，看起来像关闭了一样，这只是为了省电 - 但手机实际上并没有锁屏或进入深度休眠，所以优化会继续正常运行。推荐给锁屏时优化无法正常工作的手机使用，大多数手机不需要这个选项。",
    keepScreenOnMenuDesc = "避免屏幕熄灭时优化中断",
    screenDimDelayLabel = { s -> "$s 秒后变暗" },
    screenDimDelayDesc = "这段时间过后，屏幕会立即变黑 - 但设备仍保持唤醒状态，不会真正锁定或休眠。",
    screenDimOnlyWhileOptimizingWarning = "注意：此功能仅在应用实际进行优化时才有效 - 在此之外不会保持屏幕常亮。",
    exportLogsButton = "导出调试和错误日志",
    openLogFolderButton = "打开日志文件夹",
    logsSavedMessage = { filename -> "日志已保存到 $filename" },
    logsSaveFailed = "无法保存日志。",
    exportFolderDefault = "默认保存到下载文件夹。",
    changeDownloadFolderButton = "更改下载文件夹",
    exportFolderCustom = { name -> "保存到：$name" },
    exportFolderReset = "恢复为默认下载文件夹",
    privacySection = "隐私政策",
    privacyMenuDesc = "应用访问、存储的内容，以及绝不共享的内容",
    privacyBody = """OTIMIZADORDROID 隐私政策

1. 应用访问的数据
OtimizadorDroid 通过 Android 系统访问您手机上已安装应用的列表（名称和软件包标识符），以建立可优化的应用列表。它还会为每个应用生成并存储其优化状态（是否已编译、何时编译、使用了哪种模式，以及编译命令的文本输出）。

2. 这些数据存放在哪里
以上所有数据仅存储在您的手机本地，保存在本地数据库和应用自身的偏好设置中。OtimizadorDroid 没有自己的服务器，不请求互联网权限，也绝不会自动将任何数据发送到您的设备之外。

3. 调试日志和错误日志
手动开启"记录调试日志"（在设置中）后，应用会将执行的命令及其响应本地记录到一个文本文件中，包括已优化应用的软件包名称。同样，如果应用崩溃，技术性的错误记录会自动保存到本地文件。这些文件只有在您本人点击导出并与他人分享时才会离开您的手机 - 应用绝不会自行发送它们。

4. 与第三方共享
OtimizadorDroid 不会与第三方、自有或第三方服务器、广告网络或分析服务共享、出售或传输您的任何数据。应用中没有内置任何跟踪、广告或数据收集库。

5. Shizuku
为了执行优化，OtimizadorDroid 会连接到 Shizuku，这是一个与本应用开发者无关联的第三方开源项目。该连接完全在您自己的设备上进行，不涉及互联网，其唯一作用是让 Shizuku 在您授予的权限范围内，执行所请求的优化命令。

6. 应用权限
查询已安装的应用（建立列表）、通知（显示进度）、前台运行并防止屏幕休眠（以免优化被中断），以及忽略电池优化（可选，由您决定）。本应用不会请求相机、麦克风、通讯录、位置、短信、通话记录或互联网权限。

7. 您的权利
由于所有数据仅保留在您的手机上，您拥有完全的控制权：您可以随时通过 Android 设置清除应用的缓存/数据，从而清除所有本地存储的内容。卸载应用也会一并删除所有数据。

8. 变更
如果本应用未来开始访问新的数据类型，本政策可能会随之更新；最新版本将始终在此处的应用内提供。""",
    dataSafetySection = "数据安全",
    dataSafetyBody = """数据安全摘要

• 数据收集：OtimizadorDroid 不收集任何个人数据（姓名、电子邮件、电话、位置、通讯录、照片等）。

• 设备端处理的数据：已安装应用列表和优化状态 - 仅在本地处理和存储，绝不会发送到手机之外。

• 互联网连接：本应用不请求互联网权限，也无法连接到任何服务器。

• 第三方共享：无。没有广告、分析或跟踪 SDK。

• 传输加密：不适用，因为没有任何数据被传输。

• 数据删除：清除应用的缓存/数据或卸载应用会立即删除所有内容。

• 技术日志（调试/错误）：仅在您手动开启时才会存在。开启后，还会记录您在应用中执行的操作（例如从列表或受限应用中添加/移除应用）以及您设备本身的信息（品牌、型号和 Android 版本），仅用于帮助诊断该设备特有的问题。日志保存在本地，只有在您本人导出并分享文件时才会离开设备。

此摘要准确反映了本应用代码的实际行为，可作为填写 Google Play 管理中心"数据安全"部分的参考。""",
    shizukuInfoSection = "关于 Shizuku",
    shizukuInfoBody = """什么是 Shizuku

Shizuku 是一个第三方开源项目，它让普通应用能够执行原本需要 root 权限才能进行的 Android 系统操作 - 例如重新编译应用（`pm compile` 命令） - 其权限级别与通过 ADB 连接电脑时相同。

OtimizadorDroid 与 Shizuku 项目及其开发者没有任何隶属、赞助或认可关系。它只是一款集成了 Shizuku 公共 API 的应用，用于在无需 root 手机的情况下优化您的应用。

实际工作原理
1. 您需要单独安装 Shizuku 应用并启动其服务（通常通过无线调试/ADB 方式）。
2. 您手动授予 OtimizadorDroid 使用 Shizuku 的权限 - 该权限可随时直接在 Shizuku 应用中撤销。
3. 此后，OtimizadorDroid 便可以请求 Shizuku 对您选择的应用执行 `pm compile` 命令。

此连接完全在您的设备上进行，不涉及互联网。OtimizadorDroid 仅获取该命令的文本输出结果（例如成功或错误），仅此而已。

责任说明
Shizuku 拥有其自己的代码、隐私政策和条款 - 我们建议您直接查阅 Shizuku 项目以了解其内部工作原理的详细信息。OtimizadorDroid 仅对其如何使用 Shizuku 的公共 API（如上所述）负责。""",
)

val JapaneseStrings = Strings(
    navHome = "ホーム",
    navOptimize = "最適化",
    navSchedule = "スケジュール",
    navSettings = "設定",
    topBarTitle = "Droid Optimizer",

    systemStatus = "システム状態",
    readyToOptimize = "最適化の準備完了",
    waitingShizukuPermission = "Shizuku の権限を待っています",
    shizukuNotFound = "Shizuku が見つかりません",
    shizukuDisabled = "Shizuku は無効です",
    shizukuConnecting = "Shizuku に接続中...",
    appsDetected = { count -> "$count 個のアプリを検出しました" },
    grantShizukuAccess = "Shizuku 経由でアクセスを許可",
    modeSpeedNormalTitle = "クイック最適化",
    modeSpeedNormalDesc = "使用状況に基づく最適化。設定が速く、パフォーマンスもバランスが取れています。",
    aboutSpeedNormalDesc = "ART のデフォルトの speed-profile モードを使用します：アプリの実際の使用状況プロファイルに基づき、使用中に特定された「ホット」なコード部分のみをコンパイルします。生成が速い - これは Android がバックグラウンドで通常自動的に行っていることです。",
    modeSpeedCompleteTitle = "完全最適化",
    modeSpeedCompleteDesc = "最大限の最適化。コンパイル時間は長くなりますが、実行時のパフォーマンスが向上します。",
    aboutSpeedCompleteDesc = "speed モードを使用します：完全かつ積極的な AOT コンパイルで、アプリ全体を一度に再コンパイルします（使用状況プロファイルに依存しません）。時間はかかりますが、その後はインタープリタ/JIT 実行が一切残らないため、パフォーマンスが最大化されます。",
    modeExtremeTitle = "エクストリーム最適化",
    modeExtremeDesc = "Android が引き出せる最大限のパフォーマンス - 例外なくすべてをコンパイルします。",
    aboutExtremeDesc = "everything モードを使用します：ART の中で最も積極的なコンパイルフィルターで、speed モード自体が通常スキップするメソッド（非常に大きなメソッドなど）も含め、文字通りすべてのメソッドを強制的に AOT コンパイルします。完全モードより時間がかかりますが、可能な限り最後のパフォーマンスまで引き出します。",
    optimizeNow = "今すぐ最適化",

    globalStatus = "全体の状態",
    percentCompleted = { pct -> "$pct% 完了" },
    processing = "処理中",
    paused = "一時停止中",
    stopped = "停止中",
    optimizingCount = { done, total -> "$total 個中 $done 個のアプリを最適化中..." },
    newOptimization = "新しい最適化",
    pauseOptimization = "最適化を一時停止",
    startOptimization = "最適化を開始",
    statusOptimized = { mode -> "最適化済み（$mode）" },
    statusSkipped = "スキップ（既に最適化済み）",
    statusError = "コンパイルエラー",
    statusOptimizing = "コンパイル中...",
    statusWaiting = "キュー待機中...",
    statusPending = "待機中...",
    appDetailPackage = "パッケージ",
    appDetailMode = "使用したモード",
    appDetailTimestamp = "最適化日時",
    appDetailLog = "コマンド出力（pm compile）",
    appDetailNoLog = "まだ最適化されていません - 表示するコマンド出力がありません。",
    appDetailClose = "閉じる",
    selectedCount = { n -> "$n 個選択中" },
    cancelSelection = "キャンセル",
    optimizeSelected = { n -> "選択したものを最適化（$n）" },
    addToExceptions = "例外リストに追加",
    removeFromExceptions = "例外リストから削除",
    excludedLabel = "最適化されません",
    exceptionListButton = { n -> "例外（$n）" },
    exceptionListTitle = "例外リスト",
    exceptionListEmpty = "例外リストにアプリはありません。",
    removeAction = "削除",
    addSelectionToExceptions = "選択項目を例外に追加",
    removeSelectedExceptions = "選択項目を削除",
    exceptionSelectedCount = { n -> "$n 個選択中" },
    removeSelectionFromList = "リストから削除",
    restrictedAppsButton = "制限されたアプリ",
    restrictedAppsCount = { n -> "制限されたアプリ（$n）" },
    systemAppsButton = "システムアプリ",
    searchAppsButton = "検索",
    selectAllButton = "すべて選択",
    deselectAllButton = "すべて選択解除",

    settingsTitle = "設定",
    settingsSubtitle = "システム設定と連携オプションを調整します。",
    systemIntegration = "システム連携",
    shizukuStatus = "Shizuku の状態",
    shizukuStatusDesc = "保護されたシステム API へのアクセス。",
    shizukuActive = "有効",
    shizukuInactive = "無効",
    shizukuAuthorize = "許可する",
    shizukuInstall = "インストール",
    includeSystemApps = "システムアプリを含める",
    languageSection = "言語",
    langPortuguese = "ポルトガル語（ブラジル）",
    langEnglish = "英語",
    langSpanish = "スペイン語",
    langRomanian = "ルーマニア語",
    langFrench = "フランス語",
    langChinese = "中国語",
    langJapanese = "日本語",
    langKorean = "韓国語",
    langHindi = "ヒンディー語",
    langPortugal = "ポルトガル語（ポルトガル）",
    scheduleTitle = "スケジュール",
    scheduleSubtitle = "好きなアプリでグループを作成し、好きな時間を設定すれば自動で最適化されます。",
    scheduleWarningTitle = "注意：ワイヤレスデバッグ",
    scheduleWarningDesc = "ワイヤレスデバッグで Shizuku を有効にしている場合、端末が深いスリープに入るとスケジュールの実行が遅れることがあります（Shizuku の接続が切れる可能性があります）。アプリは15分ごとに自動的に再試行します。root化またはUSBケーブル接続の場合はこの問題は発生しません。",
    scheduleExactAlarmWarningTitle = "正確なアラームの権限が必要です",
    scheduleExactAlarmWarningDesc = "スケジュールを正確な分に実行するには（約15分ごとの確認だけでなく）、Android 12以降では追加の権限が必要です。",
    scheduleExactAlarmWarningButton = "権限を許可",
    scheduleGroupsSection = "グループ",
    scheduleCreateGroupButton = "グループを作成",
    scheduleGroupsEmpty = "まだグループがありません。好きな名前のグループを作成して始めましょう。",
    scheduleGroupNamePlaceholder = "グループの名前を入力してください",
    scheduleAppsCount = { n -> "$n 個のアプリ" },
    scheduleListSection = "スケジュール一覧",
    scheduleCreateButton = "スケジュールを作成",
    scheduleNeedsGroupFirst = "時間を設定する前に、まずグループを作成してください。",
    scheduleListEmpty = "まだスケジュールが設定されていません。",
    scheduleEveryDay = "毎日",
    scheduleNamePlaceholder = "このスケジュールの名前を入力してください",
    scheduleTimeLabel = "時刻",
    scheduleDaysLabel = "曜日",
    scheduleDaysHint = "すべて未選択のままにすると毎日実行されます。",
    scheduleModeLabel = "最適化モード",
    scheduleSecondsLabel = "秒",
    scheduleEnabledLabel = "スケジュールを有効にする",
    scheduleSaveButton = "スケジュールを保存",
    scheduleHistorySection = "履歴",
    scheduleHistoryEmpty = "まだ実行されたスケジュールはありません。",
    scheduleHistoryResult = { ok, err -> if (err > 0) "成功 $ok・エラー $err" else "成功 $ok" },
    scheduleClearHistoryButton = "消去",
    appearance = "外観",
    darkMode = "ダークモード",
    lightMode = "ライトモード",
    aboutSection = "アプリについて",
    aboutShizukuTitle = "Shizuku",
    shizukuExplanation = "root 化なしで OtimizadorDroid が高度な最適化操作を実行できるようにします。",
    appVersionLabel = "アプリバージョン",
    manageInShizukuApp = "Shizuku アプリで管理",
    shizukuBatteryButton = "Shizuku のバッテリー最適化を除外",
    shizukuBatteryDesc = "ワイヤレスデバッグでは、端末が深いスリープに入ると Shizuku の接続が切れることがあります。Shizuku のバッテリー使用も除外しておくと接続を維持しやすくなります。",
    languageMenuDesc = "アプリの言語を選択",
    appearanceMenuDesc = "テーマ、色、視覚効果",
    aboutMenuDesc = "最適化モード、Shizuku、バージョン情報",
    backAction = "戻る",
    liquidGlassToggle = "ガラス効果",
    liquidGlassDesc = "アニメーション背景と半透明のガラス効果。オフにするとよりシンプルで軽い見た目になります。",
    glassOpacityLabel = { pct -> "ガラスの透明度：$pct%" },
    glassOpacityDesc = "ドラッグしてカードをより透明に（よりガラスらしく）、またはより不透明に（端末が軽くなる）調整します。",
    addAppButton = "アプリを追加",
    addAppDialogTitle = "アプリを探す",
    addAppSearchPlaceholder = "名前で検索...",
    addAppEmpty = "アプリが見つかりません。",
    refreshAppsButton = "更新",
    addAppConfirmButton = { n -> "リストに追加（$n）" },
    completedStatus = "完了",
    termsSection = "利用規約と責任について",
    termsMenuDesc = "リスク、制限事項、およびユーザーの責任",
    termsBody = """OtimizadorDroid は Shizuku を通じて、Android システム上で実際の操作を実行します。これには、昇格されたシェル権限によるアプリの再コンパイル（pm compile）が含まれます。本アプリを使用することにより、以下の内容に同意したものとみなされます：

• 完全最適化とエクストリーム最適化はどちらも時間がかかる場合があり、再コンパイル中にバッテリー/CPU を使用します - 特にエクストリーム最適化は例外なくすべてを再コンパイルするため、より時間がかかります。
• Android はこれらの操作を安全に処理しますが、途中でプロセスを中断すると、アプリの最適化が一時的に不完全な状態になることがあります（永続的な損傷はありません）。
• システムアプリを誤って除外しても、その動作には影響しません - 除外は再コンパイルを妨げるだけで、アンインストールや無効化を行うことは一切ありません。
• 本アプリは Google、Android Open Source Project、Shizuku プロジェクトのいずれとも提携関係にありません。
• 使用はすべてお客様ご自身の責任において行われるものとします。開発者は、本アプリの使用に起因する不安定性、一時的な速度低下、その他の副作用について責任を負いません。""",
    termsAcceptButton = "OK、理解して同意します",
    termsGateTitle = "開始する前に",
    debugLogToggle = "デバッグログを記録",
    debugLogDesc = "問題を再現する前にオンにし、再現後にオフにしてください。その後、下の「ログをエクスポート」を使ってすべてを .txt ファイルに保存します。",
    debugLogSection = "デバッグログ",
    debugLogMenuDesc = "問題を診断するためにオンにし、結果をエクスポートします",
    debugLogRecordingIndicator = "ログを記録中",
    notificationPermissionTitle = "通知",
    notificationPermissionDesc = "OtimizadorDroid は画面がオフの状態でも、実際にバックグラウンドで最適化を実行します。進捗を確認できるように、通知を表示する権限が必要です。",
    notificationPermissionContinue = "続ける",
    batteryOptimizationButton = "バッテリー最適化",
    batteryOptimizationDesc = "一部のスマートフォン（Xiaomi、Samsung など）は、通知が有効でも画面オフ時に最適化中のアプリを終了させることがあります。ここで除外設定を行うことで、処理が確実に完了します。",
    batteryOptimizationActive = "有効",
    batteryOptimizationInactive = "無効",
    batteryOptimizationActivate = "有効にする",
    keepScreenOnToggle = "最適化中に画面をオンのままにする",
    keepScreenOnDesc = "画面は数秒後に暗くなり、オフになったように見えることがありますが、これは電池を節約するためだけのものです - 端末は実際にはロックされたり深いスリープに入ったりしていないため、最適化はそのまま正常に続きます。画面をロックすると最適化が正常に動作しない端末におすすめです。ほとんどの端末では必要ありません。",
    keepScreenOnMenuDesc = "画面が消えている間に最適化が止まらないようにします",
    screenDimDelayLabel = { s -> "$s 秒後に暗くする" },
    screenDimDelayDesc = "その時間が経過すると、画面はすぐに真っ暗になります - ただし端末は実際にはロックされたりスリープしたりせず、起きたままです。",
    screenDimOnlyWhileOptimizingWarning = "注意：この機能はアプリが実際に最適化を行っている間のみ動作します - それ以外の場合は画面をオンのままにしません。",
    exportLogsButton = "デバッグログとエラーログをエクスポート",
    openLogFolderButton = "ログフォルダを開く",
    logsSavedMessage = { filename -> "ログを $filename に保存しました" },
    logsSaveFailed = "ログを保存できませんでした。",
    exportFolderDefault = "デフォルトでダウンロードフォルダに保存されます。",
    changeDownloadFolderButton = "ダウンロードフォルダを変更",
    exportFolderCustom = { name -> "保存先：$name" },
    exportFolderReset = "デフォルトのダウンロードフォルダに戻す",
    privacySection = "プライバシーポリシー",
    privacyMenuDesc = "アプリがアクセス・保存する内容と、決して共有しない内容",
    privacyBody = """OTIMIZADORDROID プライバシーポリシー

1. アプリがアクセスするデータ
OtimizadorDroid は、Android システムを通じてお使いの端末にインストールされているアプリの一覧（名前とパッケージ識別子）にアクセスし、最適化可能なアプリのリストを構築します。また、各アプリについて最適化状態（コンパイル済みかどうか、いつ、どのモードで行われたか、コンパイルコマンドのテキスト出力）を生成・保存します。

2. データの保存場所
上記のすべてのデータは、お使いの端末内のローカルデータベースおよびアプリ自体の設定にのみ保存されます。OtimizadorDroid は独自のサーバーを持たず、インターネット権限を要求せず、これらのデータを自動的に端末の外部に送信することは一切ありません。

3. デバッグログとエラーログ
設定内で「デバッグログを記録」を手動でオンにすると、アプリは実行したコマンドとその応答（最適化されたアプリのパッケージ名を含む）をローカルのテキストファイルに記録します。同様に、アプリがクラッシュした場合、技術的なエラー記録が自動的にローカルファイルに保存されます。これらのファイルは、ユーザー本人がエクスポートをタップして誰かと共有した場合にのみ端末の外に出ます - アプリが自動的に送信することはありません。

4. 第三者との共有
OtimizadorDroid は、お客様のデータを第三者、自社または第三者のサーバー、広告ネットワーク、分析サービスと共有、販売、送信することは一切ありません。トラッキング、広告、データ収集ライブラリはアプリに組み込まれていません。

5. Shizuku
最適化を実行するために、OtimizadorDroid は Shizuku に接続します。Shizuku は本アプリの開発者とは提携関係にない第三者のオープンソースプロジェクトです。この接続はお客様の端末上で完結し、インターネットは関与しません。その唯一の役割は、お客様が付与した権限の範囲内で、Shizuku に要求された最適化コマンドを実行させることです。

6. アプリの権限
インストール済みアプリの照会（リストの構築）、通知（進捗の表示）、フォアグラウンドでの実行と画面スリープの防止（最適化が中断されないようにするため）、およびバッテリー最適化の除外（任意、お客様の選択による）。本アプリはカメラ、マイク、連絡先、位置情報、SMS、通話、インターネットへのアクセスを要求しません。

7. お客様の権利
すべてのデータはお客様の端末内にのみ保存されるため、完全な管理権はお客様にあります：いつでも Android の設定からアプリのキャッシュ/データを消去し、ローカルに保存されたすべての内容を削除できます。アプリをアンインストールすると、すべてのデータも一緒に削除されます。

8. 変更
本アプリが将来新しいデータにアクセスするようになった場合、本ポリシーは更新されることがあります。最新版は常にアプリ内のこちらでご確認いただけます。""",
    dataSafetySection = "データの安全性",
    dataSafetyBody = """データ安全性の概要

• データ収集：OtimizadorDroid は個人データ（氏名、メールアドレス、電話番号、位置情報、連絡先、写真など）を一切収集しません。

• 端末上で処理されるデータ：インストール済みアプリの一覧と最適化状態 - ローカルでのみ処理・保存され、端末の外部に送信されることはありません。

• インターネット接続：本アプリはインターネット権限を要求せず、いかなるサーバーにも接続できません。

• 第三者との共有：一切なし。広告、分析、トラッキング SDK はありません。

• 転送時の暗号化：データが送信されることがないため、該当しません。

• データの削除：アプリのキャッシュ/データを消去するか、アンインストールすると、すべてが即座に削除されます。

• 技術ログ（デバッグ/エラー）：手動でオンにした場合にのみ存在します。オンの間は、アプリ内で行った操作（リストや制限付きアプリへのアプリの追加/削除など）と、お使いの端末自体の情報（メーカー、機種、Android バージョン）も記録されます。これは、その端末特有の問題を診断するためだけに使用されます。ローカルに保存され、ユーザー本人がエクスポートして共有した場合にのみ端末の外に出ます。

この概要はアプリのコードの実際の挙動を正確に反映しており、Google Play Console の「データの安全性」セクションを入力する際の参考資料としてご利用いただけます。""",
    shizukuInfoSection = "Shizuku について",
    shizukuInfoBody = """Shizuku とは

Shizuku は、通常であれば root 権限が必要な Android システム操作 - アプリの再コンパイル（`pm compile` コマンド）など - を、一般のアプリが ADB 経由でパソコンに接続した際と同じレベルのアクセス権限で実行できるようにする、サードパーティのオープンソースプロジェクトです。

OtimizadorDroid は、Shizuku プロジェクトまたはその開発者と提携、後援、承認の関係にはありません。単に、端末を root 化することなくアプリを最適化するために、Shizuku の公開 API を利用しているアプリに過ぎません。

実際の仕組み
1. Shizuku アプリを別途インストールし、そのサービスを開始します（通常はワイヤレスデバッグ/ADB 経由）。
2. OtimizadorDroid に Shizuku を使用する権限を手動で付与します - この権限は Shizuku アプリから直接、いつでも取り消すことができます。
3. これ以降、OtimizadorDroid は選択したアプリに対して `pm compile` コマンドを実行するよう Shizuku に要求できるようになります。

この接続はお客様の端末上で完結し、インターネットは関与しません。OtimizadorDroid が受け取るのは、そのコマンドのテキスト出力結果（成功またはエラーなど）のみです。

責任について
Shizuku には独自のコード、プライバシーポリシー、利用規約があります - その内部的な動作の詳細については、Shizuku プロジェクトを直接ご確認いただくことをお勧めします。OtimizadorDroid は、上記で説明したように、Shizuku の公開 API をどのように使用するかについてのみ責任を負います。""",
)

val KoreanStrings = Strings(
    navHome = "홈",
    navOptimize = "최적화",
    navSchedule = "예약",
    navSettings = "설정",
    topBarTitle = "Droid Optimizer",

    systemStatus = "시스템 상태",
    readyToOptimize = "최적화 준비 완료",
    waitingShizukuPermission = "Shizuku 권한 대기 중",
    shizukuNotFound = "Shizuku를 찾을 수 없음",
    shizukuDisabled = "Shizuku 비활성화됨",
    shizukuConnecting = "Shizuku에 연결 중...",
    appsDetected = { count -> "앱 $count 개 감지됨" },
    grantShizukuAccess = "Shizuku를 통해 접근 권한 부여",
    modeSpeedNormalTitle = "빠른 최적화",
    modeSpeedNormalDesc = "사용 패턴 기반 최적화, 빠른 설정과 균형 잡힌 성능.",
    aboutSpeedNormalDesc = "ART의 기본 speed-profile 모드를 사용합니다: 앱의 실제 사용 프로필에 따라 사용 중 식별된 \"핫\" 코드 경로만 컴파일합니다. 생성 속도가 더 빠릅니다 - 이는 Android가 백그라운드에서 원래 자동으로 수행하는 작업입니다.",
    modeSpeedCompleteTitle = "전체 최적화",
    modeSpeedCompleteDesc = "최대 최적화, 컴파일 시간은 더 길지만 실행 성능이 더 좋습니다.",
    aboutSpeedCompleteDesc = "speed 모드를 사용합니다: 완전하고 적극적인 AOT 컴파일로 앱 전체를 한 번에 다시 컴파일합니다(사용 프로필에 의존하지 않음). 시간은 더 걸리지만, 이후에는 인터프리터/JIT 실행이 전혀 남지 않으므로 성능이 극대화됩니다.",
    modeExtremeTitle = "익스트림 최적화",
    modeExtremeDesc = "Android가 뽑아낼 수 있는 최대 성능 - 예외 없이 모든 것을 컴파일합니다.",
    aboutExtremeDesc = "everything 모드를 사용합니다: ART에서 가장 공격적인 컴파일 필터로, speed 모드 자체가 일반적으로 건너뛰는 메서드(예: 매우 큰 메서드)를 포함해 문자 그대로 모든 메서드를 강제로 AOT 컴파일합니다. 완전 모드보다 시간이 더 걸리지만, 가능한 마지막 성능까지 짜냅니다.",
    optimizeNow = "지금 최적화",

    globalStatus = "전체 상태",
    percentCompleted = { pct -> "$pct% 완료" },
    processing = "처리 중",
    paused = "일시 중지됨",
    stopped = "중지됨",
    optimizingCount = { done, total -> "$total 개 중 $done 개 앱 최적화 중..." },
    newOptimization = "새 최적화",
    pauseOptimization = "최적화 일시 중지",
    startOptimization = "최적화 시작",
    statusOptimized = { mode -> "최적화됨 ($mode)" },
    statusSkipped = "건너뜀 (이미 최적화됨)",
    statusError = "컴파일 오류",
    statusOptimizing = "컴파일 중...",
    statusWaiting = "대기열에 있음...",
    statusPending = "대기 중...",
    appDetailPackage = "패키지",
    appDetailMode = "사용된 모드",
    appDetailTimestamp = "최적화 시각",
    appDetailLog = "명령 출력 (pm compile)",
    appDetailNoLog = "아직 최적화되지 않음 - 표시할 명령 출력이 없습니다.",
    appDetailClose = "닫기",
    selectedCount = { n -> "$n 개 선택됨" },
    cancelSelection = "취소",
    optimizeSelected = { n -> "선택 항목 최적화 ($n)" },
    addToExceptions = "예외 목록에 추가",
    removeFromExceptions = "예외 목록에서 제거",
    excludedLabel = "최적화되지 않습니다",
    exceptionListButton = { n -> "예외 ($n)" },
    exceptionListTitle = "예외 목록",
    exceptionListEmpty = "예외 목록에 앱이 없습니다.",
    removeAction = "제거",
    addSelectionToExceptions = "선택 항목을 예외에 추가",
    removeSelectedExceptions = "선택 항목 제거",
    exceptionSelectedCount = { n -> "$n 개 선택됨" },
    removeSelectionFromList = "목록에서 제거",
    restrictedAppsButton = "제한된 앱",
    restrictedAppsCount = { n -> "제한된 앱 ($n)" },
    systemAppsButton = "시스템 앱",
    searchAppsButton = "검색",
    selectAllButton = "모두 선택",
    deselectAllButton = "모두 선택 해제",

    settingsTitle = "설정",
    settingsSubtitle = "시스템 환경설정 및 연동 옵션을 조정합니다.",
    systemIntegration = "시스템 연동",
    shizukuStatus = "Shizuku 상태",
    shizukuStatusDesc = "보호된 시스템 API에 대한 접근.",
    shizukuActive = "활성",
    shizukuInactive = "비활성",
    shizukuAuthorize = "권한 부여",
    shizukuInstall = "설치",
    includeSystemApps = "시스템 앱 포함",
    languageSection = "언어",
    langPortuguese = "포르투갈어 (브라질)",
    langEnglish = "영어",
    langSpanish = "스페인어",
    langRomanian = "루마니아어",
    langFrench = "프랑스어",
    langChinese = "중국어",
    langJapanese = "일본어",
    langKorean = "한국어",
    langHindi = "힌디어",
    langPortugal = "포르투갈어 (포르투갈)",
    scheduleTitle = "예약",
    scheduleSubtitle = "원하는 앱으로 그룹을 만들고, 원하는 시간을 설정하면 자동으로 최적화됩니다.",
    scheduleWarningTitle = "주의: 무선 디버깅",
    scheduleWarningDesc = "무선 디버깅으로 Shizuku를 활성화한 경우, 휴대폰이 深 절전 모드에 들어가면 예약이 지연될 수 있습니다(Shizuku 연결이 끊길 수 있음). 앱이 15분마다 자동으로 다시 시도합니다. 루트 또는 USB 케이블을 사용하면 이 문제가 발생하지 않습니다.",
    scheduleExactAlarmWarningTitle = "정확한 알람 권한이 필요합니다",
    scheduleExactAlarmWarningDesc = "예약이 정확한 분에 실행되도록 하려면(약 15분마다 확인하는 것이 아니라), Android 12부터는 추가 권한이 필요합니다.",
    scheduleExactAlarmWarningButton = "권한 부여",
    scheduleGroupsSection = "그룹",
    scheduleCreateGroupButton = "그룹 만들기",
    scheduleGroupsEmpty = "아직 그룹이 없습니다. 원하는 이름으로 그룹을 만들어 시작하세요.",
    scheduleGroupNamePlaceholder = "그룹 이름을 입력하세요",
    scheduleAppsCount = { n -> "앱 ${n}개" },
    scheduleListSection = "예약 목록",
    scheduleCreateButton = "예약 만들기",
    scheduleNeedsGroupFirst = "시간을 예약하려면 먼저 그룹을 만드세요.",
    scheduleListEmpty = "아직 설정된 예약이 없습니다.",
    scheduleEveryDay = "매일",
    scheduleNamePlaceholder = "이 예약의 이름을 입력하세요",
    scheduleTimeLabel = "시간",
    scheduleDaysLabel = "요일",
    scheduleDaysHint = "모두 선택 해제하면 매일 실행됩니다.",
    scheduleModeLabel = "최적화 모드",
    scheduleSecondsLabel = "초",
    scheduleEnabledLabel = "예약 활성화",
    scheduleSaveButton = "예약 저장",
    scheduleHistorySection = "기록",
    scheduleHistoryEmpty = "아직 실행된 예약이 없습니다.",
    scheduleHistoryResult = { ok, err -> if (err > 0) "성공 ${ok}개, 오류 ${err}개" else "성공 ${ok}개" },
    scheduleClearHistoryButton = "지우기",
    appearance = "화면",
    darkMode = "다크 모드",
    lightMode = "라이트 모드",
    aboutSection = "정보",
    aboutShizukuTitle = "Shizuku",
    shizukuExplanation = "루트 권한 없이도 OtimizadorDroid가 고급 최적화 작업을 실행할 수 있게 해줍니다.",
    appVersionLabel = "앱 버전",
    manageInShizukuApp = "Shizuku 앱에서 관리",
    shizukuBatteryButton = "Shizuku 배터리 최적화 예외 설정",
    shizukuBatteryDesc = "무선 디버깅 사용 시, 휴대폰이 深 절전 모드에 들어가면 Shizuku 연결이 끊길 수 있습니다. Shizuku도 배터리 최적화에서 제외하면 연결 유지에 도움이 됩니다.",
    languageMenuDesc = "앱 언어 선택",
    appearanceMenuDesc = "테마, 색상 및 시각 효과",
    aboutMenuDesc = "최적화 모드, Shizuku 및 버전",
    backAction = "뒤로",
    liquidGlassToggle = "유리 효과",
    liquidGlassDesc = "애니메이션 배경과 반투명 유리 효과. 더 간단하고 가벼운 화면을 원하면 끄세요.",
    glassOpacityLabel = { pct -> "유리 투명도: $pct%" },
    glassOpacityDesc = "카드를 더 투명하게(더 유리처럼) 또는 더 불투명하게(휴대폰에 더 가볍게) 만들려면 드래그하세요.",
    addAppButton = "앱 추가",
    addAppDialogTitle = "앱 찾기",
    addAppSearchPlaceholder = "이름으로 검색...",
    addAppEmpty = "앱을 찾을 수 없습니다.",
    refreshAppsButton = "새로고침",
    addAppConfirmButton = { n -> "목록에 추가 ($n)" },
    completedStatus = "완료됨",
    termsSection = "이용약관 및 책임",
    termsMenuDesc = "위험, 제한 사항 및 사용자 책임",
    termsBody = """OtimizadorDroid는 Shizuku를 통해 Android 시스템에서 실제 작업을 수행하며, 여기에는 상승된 셸 권한으로 앱을 다시 컴파일하는 작업(pm compile)이 포함됩니다. 본 앱을 사용함으로써 다음 사항에 동의하는 것으로 간주됩니다:

• 완전 최적화와 익스트림 최적화는 시간이 걸릴 수 있으며, 재컴파일 중에 배터리/CPU를 사용합니다 - 특히 익스트림 최적화는 예외 없이 모든 것을 재컴파일하기 때문에 더 오래 걸립니다.
• Android가 이러한 작업을 안전하게 처리하지만, 프로세스를 중간에 중단하면 앱의 최적화가 일시적으로 불완전한 상태로 남을 수 있습니다(영구적인 손상은 없습니다).
• 시스템 앱을 실수로 제외해도 작동에는 영향이 없습니다 - 제외는 재컴파일만 막을 뿐, 앱을 제거하거나 비활성화하지 않습니다.
• 본 앱은 Google, Android Open Source Project, Shizuku 프로젝트 중 어느 곳과도 제휴 관계가 없습니다.
• 사용에 대한 책임은 전적으로 사용자 본인에게 있습니다. 개발자는 본 앱 사용으로 인한 불안정성, 일시적인 속도 저하 또는 기타 부작용에 대해 책임을 지지 않습니다.""",
    termsAcceptButton = "확인, 이해했으며 동의합니다",
    termsGateTitle = "시작하기 전에",
    debugLogToggle = "디버그 로그 기록",
    debugLogDesc = "문제를 재현하기 전에 켜고 재현 후에 끄세요. 그런 다음 아래의 \"로그 내보내기\"를 사용해 모든 내용을 .txt 파일로 저장하세요.",
    debugLogSection = "디버그 로그",
    debugLogMenuDesc = "문제를 진단하려면 켜고 결과를 내보내세요",
    debugLogRecordingIndicator = "로그 기록 중",
    notificationPermissionTitle = "알림",
    notificationPermissionDesc = "OtimizadorDroid는 화면이 꺼진 상태에서도 실제로 백그라운드에서 최적화를 실행합니다. 진행 상황을 확인할 수 있도록 알림을 표시할 권한이 필요합니다.",
    notificationPermissionContinue = "계속",
    batteryOptimizationButton = "배터리 최적화",
    batteryOptimizationDesc = "일부 휴대폰(Xiaomi, Samsung 등)은 알림이 활성화되어 있어도 화면이 꺼지면 최적화 중인 앱을 종료합니다. 여기서 예외 처리하면 작업이 안정적으로 완료됩니다.",
    batteryOptimizationActive = "활성",
    batteryOptimizationInactive = "비활성",
    batteryOptimizationActivate = "활성화",
    keepScreenOnToggle = "최적화 중 화면 켜짐 유지",
    keepScreenOnDesc = "화면이 몇 초 후 어두워지고 꺼진 것처럼 보일 수 있지만, 이는 배터리 절약을 위한 것일 뿐입니다 - 휴대폰이 실제로 잠기거나 깊은 절전 모드로 들어가지 않으므로 최적화는 정상적으로 계속 진행됩니다. 화면이 잠긴 상태에서 최적화가 제대로 작동하지 않는 휴대폰에 권장됩니다. 대부분의 휴대폰에는 필요하지 않습니다.",
    keepScreenOnMenuDesc = "화면이 꺼진 상태에서 최적화가 멈추는 것을 방지합니다",
    screenDimDelayLabel = { s -> "$s 초 후 어둡게" },
    screenDimDelayDesc = "이 시간이 지나면 화면이 바로 검게 변합니다 - 하지만 기기는 실제로 잠기거나 절전 모드에 들어가지 않고 계속 깨어 있습니다.",
    screenDimOnlyWhileOptimizingWarning = "주의: 이 기능은 앱이 실제로 최적화 중일 때만 작동합니다 - 그 외에는 화면을 켜진 상태로 유지하지 않습니다.",
    exportLogsButton = "디버그 및 오류 로그 내보내기",
    openLogFolderButton = "로그 폴더 열기",
    logsSavedMessage = { filename -> "로그가 $filename 에 저장되었습니다" },
    logsSaveFailed = "로그를 저장할 수 없습니다.",
    exportFolderDefault = "기본적으로 다운로드 폴더에 저장됩니다.",
    changeDownloadFolderButton = "다운로드 폴더 변경",
    exportFolderCustom = { name -> "저장 위치: $name" },
    exportFolderReset = "기본 다운로드 폴더로 재설정",
    privacySection = "개인정보 처리방침",
    privacyMenuDesc = "앱이 접근·저장하는 정보와 절대 공유하지 않는 정보",
    privacyBody = """OTIMIZADORDROID 개인정보 처리방침

1. 앱이 접근하는 데이터
OtimizadorDroid는 Android 시스템을 통해 휴대폰에 설치된 앱 목록(이름 및 패키지 식별자)에 접근하여 최적화할 수 있는 앱 목록을 구성합니다. 또한 각 앱에 대해 최적화 상태(컴파일 여부, 시기, 사용된 모드, 컴파일 명령의 텍스트 출력)를 생성하고 저장합니다.

2. 데이터 저장 위치
위의 모든 데이터는 오직 사용자의 휴대폰 내에서만, 로컬 데이터베이스와 앱 자체의 환경설정에 저장됩니다. OtimizadorDroid는 자체 서버가 없으며, 인터넷 권한을 요청하지 않고, 이러한 데이터를 기기 밖으로 자동으로 전송하는 일이 절대 없습니다.

3. 디버그 로그 및 오류 로그
설정에서 "디버그 로그 기록"을 수동으로 켜면, 앱은 실행한 명령과 그 응답(최적화된 앱의 패키지 이름 포함)을 로컬 텍스트 파일에 기록합니다. 마찬가지로 앱이 충돌하면 기술적인 오류 기록이 로컬 파일에 자동으로 저장됩니다. 이러한 파일은 사용자가 직접 내보내기를 눌러 다른 사람과 공유할 때만 휴대폰을 벗어납니다 - 앱이 스스로 전송하는 일은 없습니다.

4. 제3자와의 공유
OtimizadorDroid는 사용자의 데이터를 제3자, 자체 또는 제3자 서버, 광고 네트워크, 분석 서비스와 공유, 판매, 전송하지 않습니다. 앱에는 추적, 광고 또는 데이터 수집 라이브러리가 전혀 내장되어 있지 않습니다.

5. Shizuku
최적화를 수행하기 위해 OtimizadorDroid는 본 앱 개발자와 제휴 관계가 없는 제3자 오픈소스 프로젝트인 Shizuku에 연결합니다. 이 연결은 전적으로 사용자 본인의 기기에서 이루어지며 인터넷을 사용하지 않고, 사용자가 부여한 권한 내에서 요청된 최적화 명령을 Shizuku가 실행하도록 하는 역할만 합니다.

6. 앱 권한
설치된 앱 조회(목록 구성), 알림(진행 상황 표시), 포그라운드 실행 및 화면 절전 방지(최적화가 중단되지 않도록 함), 배터리 최적화 무시(선택 사항, 사용자 선택). 본 앱은 카메라, 마이크, 연락처, 위치, SMS, 통화 또는 인터넷 권한을 요청하지 않습니다.

7. 사용자의 권리
모든 데이터가 사용자의 휴대폰에만 남아 있으므로, 사용자는 완전한 통제권을 가집니다: 언제든지 Android 설정을 통해 앱의 캐시/데이터를 삭제하여 로컬에 저장된 모든 내용을 지울 수 있습니다. 앱을 제거하면 모든 데이터도 함께 삭제됩니다.

8. 변경 사항
향후 앱이 새로운 데이터에 접근하게 될 경우 본 정책이 업데이트될 수 있습니다. 최신 버전은 항상 앱 내 이 위치에서 확인할 수 있습니다.""",
    dataSafetySection = "데이터 보안",
    dataSafetyBody = """데이터 보안 요약

• 데이터 수집: OtimizadorDroid는 개인 데이터(이름, 이메일, 전화번호, 위치, 연락처, 사진 등)를 전혀 수집하지 않습니다.

• 기기 내에서 처리되는 데이터: 설치된 앱 목록 및 최적화 상태 - 로컬에서만 처리 및 저장되며, 휴대폰 밖으로 전송되지 않습니다.

• 인터넷 연결: 본 앱은 인터넷 권한을 요청하지 않으며 어떤 서버에도 연결할 수 없습니다.

• 제3자 공유: 없음. 광고, 분석 또는 추적 SDK가 없습니다.

• 전송 중 암호화: 전송되는 데이터가 없으므로 해당 사항 없음.

• 데이터 삭제: 앱의 캐시/데이터를 지우거나 제거하면 모든 것이 즉시 삭제됩니다.

• 기술 로그(디버그/오류): 사용자가 수동으로 켰을 때만 존재합니다. 켜져 있는 동안에는 앱에서 수행한 작업(목록이나 제한된 앱에서 앱 추가/제거 등)과 사용자 기기 자체 정보(제조사, 모델, Android 버전)도 기록되며, 이는 해당 기기에 특화된 문제를 진단하는 데에만 사용됩니다. 로컬에 저장되고, 사용자가 직접 내보내고 공유할 때만 기기를 벗어납니다.

이 요약은 앱 코드의 실제 동작을 정확히 반영하며, Google Play Console의 "데이터 보안" 섹션을 작성할 때 참고 자료로 사용할 수 있습니다.""",
    shizukuInfoSection = "Shizuku 정보",
    shizukuInfoBody = """Shizuku란 무엇인가

Shizuku는 일반 앱이 보통 루트 권한이 필요한 Android 시스템 작업 - 앱 재컴파일(`pm compile` 명령)과 같은 - 을, ADB로 연결했을 때 컴퓨터가 갖는 것과 동일한 수준의 접근 권한으로 수행할 수 있게 해주는 제3자 오픈소스 프로젝트입니다.

OtimizadorDroid는 Shizuku 프로젝트 또는 그 개발자와 제휴, 후원 또는 보증 관계가 전혀 없습니다. 단지 휴대폰을 루팅하지 않고도 앱을 최적화하기 위해 Shizuku의 공개 API를 통합한 앱일 뿐입니다.

실제 작동 방식
1. Shizuku 앱을 별도로 설치하고 서비스를 시작합니다(일반적으로 무선 디버깅/ADB를 통해).
2. OtimizadorDroid에 Shizuku 사용 권한을 수동으로 부여합니다 - 이 권한은 Shizuku 앱에서 언제든지 직접 취소할 수 있습니다.
3. 이후 OtimizadorDroid는 사용자가 선택한 앱에 대해 `pm compile` 명령을 실행하도록 Shizuku에 요청할 수 있습니다.

이 연결은 전적으로 사용자의 기기에서 이루어지며 인터넷을 사용하지 않습니다. OtimizadorDroid는 해당 명령의 텍스트 출력 결과(예: 성공 또는 오류)만 받을 뿐, 그 이상은 없습니다.

책임
Shizuku는 자체 코드, 개인정보 처리방침 및 약관을 가지고 있습니다 - 내부 작동 방식에 대한 자세한 내용은 Shizuku 프로젝트를 직접 확인하시기를 권장합니다. OtimizadorDroid는 위에서 설명한 대로 Shizuku의 공개 API를 사용하는 방식에 대해서만 책임을 집니다.""",
)

val HindiStrings = Strings(
    navHome = "होम",
    navOptimize = "ऑप्टिमाइज़ करें",
    navSchedule = "शेड्यूल",
    navSettings = "सेटिंग्स",
    topBarTitle = "Droid Optimizer",

    systemStatus = "सिस्टम स्थिति",
    readyToOptimize = "ऑप्टिमाइज़ करने के लिए तैयार",
    waitingShizukuPermission = "Shizuku अनुमति की प्रतीक्षा में",
    shizukuNotFound = "Shizuku नहीं मिला",
    shizukuDisabled = "Shizuku अक्षम है",
    shizukuConnecting = "Shizuku से कनेक्ट हो रहा है...",
    appsDetected = { count -> "$count ऐप्स मिले" },
    grantShizukuAccess = "Shizuku के ज़रिए एक्सेस दें",
    modeSpeedNormalTitle = "त्वरित ऑप्टिमाइज़ेशन",
    modeSpeedNormalDesc = "उपयोग के आधार पर ऑप्टिमाइज़ेशन, तेज़ सेटअप और संतुलित प्रदर्शन।",
    aboutSpeedNormalDesc = "ART के डिफ़ॉल्ट speed-profile मोड का उपयोग करता है: ऐप की वास्तविक उपयोग प्रोफ़ाइल के अनुसार, केवल उपयोग के दौरान पहचाने गए \"हॉट\" कोड हिस्सों को कंपाइल करता है। तेज़ी से तैयार होता है - यह वही है जो Android खुद पृष्ठभूमि में सामान्य रूप से करता है।",
    modeSpeedCompleteTitle = "पूर्ण ऑप्टिमाइज़ेशन",
    modeSpeedCompleteDesc = "अधिकतम ऑप्टिमाइज़ेशन, कंपाइल समय अधिक लेकिन बेहतर रनटाइम प्रदर्शन।",
    aboutSpeedCompleteDesc = "speed मोड का उपयोग करता है: पूर्ण, आक्रामक AOT कंपाइलेशन, पूरे ऐप को एक साथ फिर से कंपाइल करता है (उपयोग प्रोफ़ाइल पर निर्भर नहीं)। अधिक समय लगता है, लेकिन प्रदर्शन को अधिकतम करता है क्योंकि बाद में कुछ भी इंटरप्रेटेड/जस्ट-इन-टाइम नहीं रहता।",
    modeExtremeTitle = "एक्सट्रीम ऑप्टिमाइज़ेशन",
    modeExtremeDesc = "Android जितना प्रदर्शन दे सकता है, उतना अधिकतम - बिना किसी अपवाद के सब कुछ कंपाइल करता है।",
    aboutExtremeDesc = "everything मोड का उपयोग करता है: ART का सबसे आक्रामक कंपाइलेशन फ़िल्टर, जो लगभग हर मेथड को AOT कंपाइल करने के लिए मजबूर करता है, यहां तक कि जिन्हें speed मोड सामान्य रूप से छोड़ देता है (जैसे बहुत बड़े मेथड)। पूर्ण मोड से अधिक समय लगता है, लेकिन जितना संभव हो उतना अंतिम प्रदर्शन निचोड़ लेता है।",
    optimizeNow = "अभी ऑप्टिमाइज़ करें",

    globalStatus = "समग्र स्थिति",
    percentCompleted = { pct -> "$pct% पूर्ण" },
    processing = "प्रोसेस हो रहा है",
    paused = "रोका गया",
    stopped = "रुका हुआ",
    optimizingCount = { done, total -> "$total में से $done ऐप्स ऑप्टिमाइज़ हो रहे हैं..." },
    newOptimization = "नया ऑप्टिमाइज़ेशन",
    pauseOptimization = "ऑप्टिमाइज़ेशन रोकें",
    startOptimization = "ऑप्टिमाइज़ेशन शुरू करें",
    statusOptimized = { mode -> "ऑप्टिमाइज़ हो गया ($mode)" },
    statusSkipped = "छोड़ा गया (पहले से ऑप्टिमाइज़)",
    statusError = "कंपाइल त्रुटि",
    statusOptimizing = "कंपाइल हो रहा है...",
    statusWaiting = "कतार में...",
    statusPending = "प्रतीक्षा में...",
    appDetailPackage = "पैकेज",
    appDetailMode = "उपयोग किया गया मोड",
    appDetailTimestamp = "ऑप्टिमाइज़ किया गया",
    appDetailLog = "कमांड आउटपुट (pm compile)",
    appDetailNoLog = "अभी तक ऑप्टिमाइज़ नहीं हुआ - दिखाने के लिए कोई कमांड आउटपुट नहीं है।",
    appDetailClose = "बंद करें",
    selectedCount = { n -> "$n चयनित" },
    cancelSelection = "रद्द करें",
    optimizeSelected = { n -> "चयनित को ऑप्टिमाइज़ करें ($n)" },
    addToExceptions = "अपवाद सूची में जोड़ें",
    removeFromExceptions = "अपवाद सूची से हटाएं",
    excludedLabel = "ऑप्टिमाइज़ नहीं किया जाएगा",
    exceptionListButton = { n -> "अपवाद ($n)" },
    exceptionListTitle = "अपवाद सूची",
    exceptionListEmpty = "अपवाद सूची में कोई ऐप नहीं है।",
    removeAction = "हटाएं",
    addSelectionToExceptions = "चयन को अपवादों में जोड़ें",
    removeSelectedExceptions = "चयनित हटाएं",
    exceptionSelectedCount = { n -> "$n चयनित" },
    removeSelectionFromList = "सूची से हटाएं",
    restrictedAppsButton = "प्रतिबंधित ऐप्स",
    restrictedAppsCount = { n -> "प्रतिबंधित ऐप्स ($n)" },
    systemAppsButton = "सिस्टम ऐप्स",
    searchAppsButton = "खोजें",
    selectAllButton = "सभी चुनें",
    deselectAllButton = "सभी अचयनित करें",

    settingsTitle = "सेटिंग्स",
    settingsSubtitle = "सिस्टम प्राथमिकताएं और एकीकरण विकल्प समायोजित करें।",
    systemIntegration = "सिस्टम एकीकरण",
    shizukuStatus = "Shizuku स्थिति",
    shizukuStatusDesc = "सुरक्षित सिस्टम API तक पहुंच।",
    shizukuActive = "सक्रिय",
    shizukuInactive = "निष्क्रिय",
    shizukuAuthorize = "अनुमति दें",
    shizukuInstall = "इंस्टॉल करें",
    includeSystemApps = "सिस्टम ऐप्स शामिल करें",
    languageSection = "भाषा",
    langPortuguese = "पुर्तगाली (ब्राज़ील)",
    langEnglish = "अंग्रेज़ी",
    langSpanish = "स्पेनिश",
    langRomanian = "रोमानियाई",
    langFrench = "फ़्रेंच",
    langChinese = "चीनी",
    langJapanese = "जापानी",
    langKorean = "कोरियाई",
    langHindi = "हिंदी",
    langPortugal = "पुर्तगाली (पुर्तगाल)",
    scheduleTitle = "शेड्यूल",
    scheduleSubtitle = "अपनी पसंद के ऐप्स से समूह बनाएं और अपनी पसंद का समय सेट करें, ताकि वे खुद ऑप्टिमाइज़ हो जाएं।",
    scheduleWarningTitle = "चेतावनी: वायरलेस डिबगिंग",
    scheduleWarningDesc = "यदि आप वायरलेस डिबगिंग के ज़रिए Shizuku सक्रिय करते हैं, तो फ़ोन के गहरी नींद में जाने पर शेड्यूल देर से चल सकते हैं (Shizuku का कनेक्शन टूट सकता है)। ऐप हर 15 मिनट में स्वचालित रूप से फिर से कोशिश करता है। रूट या USB केबल के साथ ऐसा नहीं होता।",
    scheduleExactAlarmWarningTitle = "सटीक अलार्म अनुमति आवश्यक",
    scheduleExactAlarmWarningDesc = "शेड्यूल को सही मिनट पर चलाने के लिए (सिर्फ हर ~15 मिनट में नहीं), Android 12 से एक अतिरिक्त अनुमति की आवश्यकता होती है।",
    scheduleExactAlarmWarningButton = "अनुमति दें",
    scheduleGroupsSection = "समूह",
    scheduleCreateGroupButton = "समूह बनाएं",
    scheduleGroupsEmpty = "अभी तक कोई समूह नहीं है। शुरू करने के लिए अपनी पसंद के नाम से एक समूह बनाएं।",
    scheduleGroupNamePlaceholder = "समूह के लिए एक नाम चुनें",
    scheduleAppsCount = { n -> "$n ऐप" },
    scheduleListSection = "शेड्यूल सूची",
    scheduleCreateButton = "शेड्यूल बनाएं",
    scheduleNeedsGroupFirst = "समय शेड्यूल करने से पहले एक समूह बनाएं।",
    scheduleListEmpty = "अभी तक कोई शेड्यूल सेट नहीं है।",
    scheduleEveryDay = "हर दिन",
    scheduleNamePlaceholder = "इस शेड्यूल के लिए एक नाम चुनें",
    scheduleTimeLabel = "समय",
    scheduleDaysLabel = "सप्ताह के दिन",
    scheduleDaysHint = "हर दिन चलाने के लिए सब कुछ अनचेक छोड़ दें।",
    scheduleModeLabel = "ऑप्टिमाइज़ेशन मोड",
    scheduleSecondsLabel = "सेकंड",
    scheduleEnabledLabel = "शेड्यूल सक्षम",
    scheduleSaveButton = "शेड्यूल सहेजें",
    scheduleHistorySection = "इतिहास",
    scheduleHistoryEmpty = "अभी तक कोई शेड्यूल नहीं चला है।",
    scheduleHistoryResult = { ok, err -> if (err > 0) "$ok सफल, $err त्रुटि/त्रुटियां" else "$ok सफल" },
    scheduleClearHistoryButton = "साफ़ करें",
    appearance = "दिखावट",
    darkMode = "डार्क मोड",
    lightMode = "लाइट मोड",
    aboutSection = "ऐप के बारे में",
    aboutShizukuTitle = "Shizuku",
    shizukuExplanation = "OtimizadorDroid को बिना सीधे root के उन्नत ऑप्टिमाइज़ेशन कार्य करने देता है।",
    appVersionLabel = "ऐप वर्शन",
    manageInShizukuApp = "Shizuku ऐप में प्रबंधित करें",
    shizukuBatteryButton = "Shizuku के लिए बैटरी छूट दें",
    shizukuBatteryDesc = "वायरलेस डिबगिंग में, फ़ोन गहरी नींद में जाने पर Shizuku डिस्कनेक्ट हो सकता है। इसकी बैटरी को भी छूट देने से कनेक्शन बनाए रखने में मदद मिलती है।",
    languageMenuDesc = "ऐप की भाषा चुनें",
    appearanceMenuDesc = "थीम, रंग और विज़ुअल इफ़ेक्ट्स",
    aboutMenuDesc = "ऑप्टिमाइज़ेशन मोड, Shizuku और वर्शन",
    backAction = "वापस",
    liquidGlassToggle = "ग्लास इफ़ेक्ट",
    liquidGlassDesc = "एनिमेटेड बैकग्राउंड और पारभासी ग्लास इफ़ेक्ट। सरल और हल्के लुक के लिए इसे बंद करें।",
    glassOpacityLabel = { pct -> "ग्लास पारदर्शिता: $pct%" },
    glassOpacityDesc = "कार्ड्स को अधिक पारदर्शी (अधिक ग्लास जैसा) या अधिक ठोस (फ़ोन के लिए हल्का) बनाने के लिए खींचें।",
    addAppButton = "ऐप जोड़ें",
    addAppDialogTitle = "ऐप खोजें",
    addAppSearchPlaceholder = "नाम से खोजें...",
    addAppEmpty = "कोई ऐप नहीं मिला।",
    refreshAppsButton = "रीफ़्रेश करें",
    addAppConfirmButton = { n -> "सूची में जोड़ें ($n)" },
    completedStatus = "पूर्ण",
    termsSection = "उपयोग की शर्तें और ज़िम्मेदारी",
    termsMenuDesc = "जोखिम, सीमाएं और उपयोगकर्ता की ज़िम्मेदारी",
    termsBody = """OtimizadorDroid, Shizuku के माध्यम से आपके Android सिस्टम पर वास्तविक कार्य करता है, जिसमें उन्नत शेल अनुमतियों के साथ ऐप्स को फिर से कंपाइल करना (pm compile) शामिल है। इस ऐप का उपयोग करके, आप स्वीकार करते हैं कि:

• पूर्ण और एक्सट्रीम ऑप्टिमाइज़ेशन दोनों में समय लग सकता है और रीकंपाइलेशन के दौरान बैटरी/CPU का उपयोग हो सकता है - खासकर एक्सट्रीम, क्योंकि यह बिना किसी अपवाद के लगभग हर चीज़ को फिर से कंपाइल करता है।
• हालांकि Android इन कार्यों को सुरक्षित रूप से संभालता है, प्रक्रिया को बीच में रोकने से किसी ऐप का ऑप्टिमाइज़ेशन अस्थायी रूप से अधूरा रह सकता है (कोई स्थायी नुकसान नहीं)।
• गलती से किसी सिस्टम ऐप को बाहर करने से उसके काम करने के तरीके पर कोई असर नहीं पड़ता - बहिष्करण केवल रीकंपाइलेशन को रोकता है, यह कभी भी किसी चीज़ को अनइंस्टॉल या अक्षम नहीं करता।
• यह ऐप Google, Android Open Source Project, या Shizuku प्रोजेक्ट से संबद्ध नहीं है।
• उपयोग पूरी तरह से आपकी अपनी ज़िम्मेदारी पर है। डेवलपर इस ऐप के उपयोग से उत्पन्न किसी भी अस्थिरता, अस्थायी धीमेपन, या अन्य दुष्प्रभाव के लिए उत्तरदायी नहीं है।""",
    termsAcceptButton = "ठीक है, मैं समझता/समझती हूं और स्वीकार करता/करती हूं",
    termsGateTitle = "शुरू करने से पहले",
    debugLogToggle = "डिबग लॉग रिकॉर्ड करें",
    debugLogDesc = "किसी समस्या को दोबारा उत्पन्न करने से पहले चालू करें और बाद में बंद करें। फिर सब कुछ .txt फ़ाइल में सहेजने के लिए नीचे \"लॉग्स एक्सपोर्ट करें\" का उपयोग करें।",
    debugLogSection = "डिबग लॉग",
    debugLogMenuDesc = "समस्याओं का निदान करने के लिए चालू करें और परिणाम एक्सपोर्ट करें",
    debugLogRecordingIndicator = "लॉग रिकॉर्ड हो रहा है",
    notificationPermissionTitle = "सूचनाएं",
    notificationPermissionDesc = "OtimizadorDroid वास्तव में पृष्ठभूमि में ऑप्टिमाइज़ेशन चलाता है, भले ही स्क्रीन बंद हो। आपको प्रगति दिखाने के लिए हमें सूचना दिखाने की अनुमति चाहिए।",
    notificationPermissionContinue = "जारी रखें",
    batteryOptimizationButton = "बैटरी ऑप्टिमाइज़ेशन",
    batteryOptimizationDesc = "कुछ फ़ोन (Xiaomi, Samsung, आदि) स्क्रीन बंद होने पर ऑप्टिमाइज़ेशन के दौरान ऐप को बंद कर देते हैं, भले ही सूचना सक्रिय हो। प्रक्रिया को भरोसेमंद तरीके से पूरा करने के लिए यहां छूट दें।",
    batteryOptimizationActive = "सक्रिय",
    batteryOptimizationInactive = "निष्क्रिय",
    batteryOptimizationActivate = "सक्रिय करें",
    keepScreenOnToggle = "ऑप्टिमाइज़ेशन के दौरान स्क्रीन चालू रखें",
    keepScreenOnDesc = "कुछ सेकंड बाद स्क्रीन धुंधली होकर बंद जैसी दिख सकती है, ये सिर्फ बैटरी बचाने के लिए है - लेकिन फ़ोन असल में लॉक या गहरी नींद में नहीं जाता, इसलिए ऑप्टिमाइज़ेशन सामान्य रूप से चलता रहता है। उन फ़ोन के लिए अनुशंसित है जो स्क्रीन लॉक होने पर ठीक से काम नहीं करते। ज़्यादातर फ़ोन को इसकी ज़रूरत नहीं होती।",
    keepScreenOnMenuDesc = "स्क्रीन बंद होने पर ऑप्टिमाइज़ेशन रुकने से बचाता है",
    screenDimDelayLabel = { s -> "$s सेकंड बाद धुंधला करें" },
    screenDimDelayDesc = "इस समय के बाद, स्क्रीन तुरंत काली हो जाती है - लेकिन डिवाइस असल में लॉक या स्लीप हुए बिना जागता रहता है।",
    screenDimOnlyWhileOptimizingWarning = "ध्यान दें: यह सुविधा केवल तब काम करती है जब ऐप वास्तव में ऑप्टिमाइज़ कर रहा हो - इसके अलावा स्क्रीन को चालू नहीं रखती।",
    exportLogsButton = "डिबग और एरर लॉग एक्सपोर्ट करें",
    openLogFolderButton = "लॉग फ़ोल्डर खोलें",
    logsSavedMessage = { filename -> "लॉग $filename में सहेजा गया" },
    logsSaveFailed = "लॉग सहेजा नहीं जा सका।",
    exportFolderDefault = "डिफ़ॉल्ट रूप से डाउनलोड फ़ोल्डर में सहेजता है।",
    changeDownloadFolderButton = "डाउनलोड फ़ोल्डर बदलें",
    exportFolderCustom = { name -> "यहां सहेजा जा रहा है: $name" },
    exportFolderReset = "डिफ़ॉल्ट डाउनलोड फ़ोल्डर पर वापस जाएं",
    privacySection = "गोपनीयता नीति",
    privacyMenuDesc = "ऐप क्या एक्सेस, स्टोर करता है, और कभी साझा नहीं करता",
    privacyBody = """OTIMIZADORDROID गोपनीयता नीति

1. ऐप जिन डेटा तक पहुंचता है
OtimizadorDroid आपके फ़ोन पर इंस्टॉल किए गए ऐप्स की सूची (नाम और पैकेज पहचानकर्ता) तक Android सिस्टम के माध्यम से पहुंचता है, ताकि उन ऐप्स की सूची बनाई जा सके जिन्हें ऑप्टिमाइज़ किया जा सकता है। यह प्रत्येक ऐप के लिए उसकी ऑप्टिमाइज़ेशन स्थिति (चाहे वह कंपाइल हुआ हो, कब, किस मोड के साथ, और कंपाइल कमांड का टेक्स्ट आउटपुट) भी उत्पन्न और संग्रहीत करता है।

2. यह डेटा कहां रहता है
उपरोक्त सभी डेटा केवल आपके फ़ोन पर, एक स्थानीय डेटाबेस और ऐप की अपनी प्राथमिकताओं में संग्रहीत किया जाता है। OtimizadorDroid का अपना कोई सर्वर नहीं है, यह इंटरनेट अनुमति का अनुरोध नहीं करता, और यह इनमें से किसी भी डेटा को कभी भी स्वचालित रूप से आपके डिवाइस के बाहर नहीं भेजता।

3. डिबग लॉग और एरर लॉग
सेटिंग्स में "डिबग लॉग रिकॉर्ड करें" को मैन्युअल रूप से चालू करने पर, ऐप स्थानीय रूप से एक टेक्स्ट फ़ाइल में चलाए गए कमांड्स और उनकी प्रतिक्रियाओं को लॉग करता है, जिसमें ऑप्टिमाइज़ किए गए ऐप्स के पैकेज नाम शामिल हैं। इसी तरह, यदि ऐप क्रैश हो जाता है, तो एक तकनीकी एरर रिकॉर्ड स्वचालित रूप से एक स्थानीय फ़ाइल में सहेजा जाता है। ये फ़ाइलें आपके फ़ोन को तभी छोड़ती हैं जब आप स्वयं एक्सपोर्ट पर टैप करते हैं और फ़ाइल को किसी के साथ साझा करते हैं - ऐप कभी भी इन्हें अपने आप नहीं भेजता।

4. तीसरे पक्ष के साथ साझाकरण
OtimizadorDroid आपके किसी भी डेटा को तीसरे पक्षों, अपने या तीसरे पक्ष के सर्वरों, विज्ञापन नेटवर्क, या एनालिटिक्स सेवाओं के साथ साझा, बेचता या प्रसारित नहीं करता। ऐप में कोई ट्रैकिंग, विज्ञापन, या डेटा-संग्रह लाइब्रेरी अंतर्निहित नहीं है।

5. Shizuku
ऑप्टिमाइज़ेशन करने के लिए, OtimizadorDroid, Shizuku से जुड़ता है, जो इस ऐप के डेवलपर से असंबद्ध एक तृतीय-पक्ष ओपन-सोर्स प्रोजेक्ट है। यह कनेक्शन पूरी तरह से आपके अपने डिवाइस पर होता है, इसमें इंटरनेट शामिल नहीं होता, और यह केवल Shizuku को, आपके द्वारा दी गई अनुमति के साथ, अनुरोधित ऑप्टिमाइज़ेशन कमांड चलाने देने के लिए काम करता है।

6. ऐप अनुमतियां
इंस्टॉल किए गए ऐप्स को क्वेरी करना (सूची बनाना), सूचनाएं (प्रगति दिखाना), फ़ोरग्राउंड में चलना और स्क्रीन को सोने से रोकना (ताकि ऑप्टिमाइज़ेशन बाधित न हो), और बैटरी ऑप्टिमाइज़ेशन को नज़रअंदाज़ करना (वैकल्पिक, आपकी पसंद)। ऐप कैमरा, माइक्रोफ़ोन, संपर्क, स्थान, SMS, कॉल, या इंटरनेट का अनुरोध नहीं करता।

7. आपके अधिकार
चूंकि सभी डेटा केवल आपके फ़ोन पर रहता है, आपके पास पूर्ण नियंत्रण है: आप किसी भी समय Android की सेटिंग्स के माध्यम से ऐप का कैश/डेटा साफ़ कर सकते हैं, जिससे स्थानीय रूप से संग्रहीत सब कुछ मिट जाता है। ऐप को अनइंस्टॉल करने से सभी डेटा भी साथ में हट जाता है।

8. परिवर्तन
यदि भविष्य में ऐप नए डेटा तक पहुंचना शुरू करता है तो इस नीति को अपडेट किया जा सकता है; नवीनतम संस्करण हमेशा यहां, ऐप के भीतर उपलब्ध रहेगा।""",
    dataSafetySection = "डेटा सुरक्षा",
    dataSafetyBody = """डेटा सुरक्षा सारांश

• डेटा संग्रह: OtimizadorDroid कोई व्यक्तिगत डेटा (नाम, ईमेल, फ़ोन, स्थान, संपर्क, फ़ोटो, आदि) एकत्र नहीं करता।

• डिवाइस पर प्रोसेस किया गया डेटा: इंस्टॉल किए गए ऐप्स की सूची और ऑप्टिमाइज़ेशन स्थिति - केवल स्थानीय रूप से प्रोसेस और संग्रहीत, फ़ोन के बाहर कभी नहीं भेजा जाता।

• इंटरनेट कनेक्शन: ऐप इंटरनेट अनुमति का अनुरोध नहीं करता और किसी भी सर्वर से कनेक्ट नहीं हो सकता।

• तीसरे पक्ष के साथ साझाकरण: कोई नहीं। कोई विज्ञापन, एनालिटिक्स, या ट्रैकिंग SDK नहीं।

• ट्रांज़िट में एन्क्रिप्शन: लागू नहीं, क्योंकि कोई डेटा प्रसारित नहीं होता।

• डेटा हटाना: ऐप का कैश/डेटा साफ़ करने या इसे अनइंस्टॉल करने से सब कुछ तुरंत हट जाता है।

• तकनीकी लॉग (डिबग/एरर): केवल तभी मौजूद होते हैं जब आप उन्हें मैन्युअल रूप से चालू करते हैं। चालू होने पर, यह ऐप में की गई कार्रवाइयों (जैसे सूची या प्रतिबंधित ऐप्स से ऐप्स जोड़ना/हटाना) और आपके डिवाइस की अपनी जानकारी (ब्रांड, मॉडल और Android वर्शन) को भी रिकॉर्ड करता है, केवल उस डिवाइस से जुड़ी समस्याओं का निदान करने में मदद के लिए। यह स्थानीय रूप से सहेजा रहता है, और केवल तभी डिवाइस छोड़ता है जब आप स्वयं फ़ाइल एक्सपोर्ट और साझा करते हैं।

यह सारांश ऐप के कोड के वास्तविक व्यवहार को सटीक रूप से दर्शाता है और Google Play Console के "डेटा सुरक्षा" अनुभाग को भरते समय संदर्भ के रूप में उपयोग किया जा सकता है।""",
    shizukuInfoSection = "Shizuku के बारे में",
    shizukuInfoBody = """Shizuku क्या है

Shizuku एक तृतीय-पक्ष, ओपन-सोर्स प्रोजेक्ट है जो सामान्य ऐप्स को वे Android सिस्टम कार्य करने देता है जिनके लिए आमतौर पर root की आवश्यकता होती - जैसे ऐप्स को फिर से कंपाइल करना (`pm compile` कमांड) - उसी एक्सेस स्तर का उपयोग करते हुए जो आपके कंप्यूटर को ADB के माध्यम से जुड़े होने पर प्राप्त होता है।

OtimizadorDroid, Shizuku प्रोजेक्ट या इसके डेवलपर्स से संबद्ध, प्रायोजित, या अनुमोदित नहीं है। यह बस एक ऐसा ऐप है जो आपके फ़ोन को रूट किए बिना आपके ऐप्स को ऑप्टिमाइज़ करने के लिए Shizuku के सार्वजनिक API को एकीकृत करता है।

व्यवहार में यह कैसे काम करता है
1. आप Shizuku ऐप को अलग से इंस्टॉल करते हैं और इसकी सेवा शुरू करते हैं (आमतौर पर वायरलेस डिबगिंग/ADB के माध्यम से)।
2. आप मैन्युअल रूप से OtimizadorDroid को Shizuku का उपयोग करने की अनुमति देते हैं - इस अनुमति को Shizuku ऐप से सीधे कभी भी रद्द किया जा सकता है।
3. उसके बाद, OtimizadorDroid आपके द्वारा चुने गए ऐप्स पर `pm compile` कमांड चलाने के लिए Shizuku से अनुरोध कर सकता है।

यह कनेक्शन पूरी तरह से आपके डिवाइस पर होता है, इसमें इंटरनेट शामिल नहीं होता। OtimizadorDroid को केवल उस कमांड का टेक्स्ट आउटपुट (जैसे सफलता या त्रुटि) वापस मिलता है, इससे अधिक कुछ नहीं।

ज़िम्मेदारी
Shizuku का अपना कोड, गोपनीयता नीति, और शर्तें हैं - हम अनुशंसा करते हैं कि इसके आंतरिक कार्य के विवरण के लिए सीधे Shizuku प्रोजेक्ट से जांच करें। OtimizadorDroid केवल यह जिम्मेदार है कि यह ऊपर वर्णित अनुसार Shizuku के सार्वजनिक API का उपयोग कैसे करता है।""",
)

val PortugalStrings = Strings(
    navHome = "Início",
    navOptimize = "Otimizar",
    navSchedule = "Agendar",
    navSettings = "Definições",
    topBarTitle = "Droid Optimizer",

    systemStatus = "Estado do Sistema",
    readyToOptimize = "Pronto a Otimizar",
    waitingShizukuPermission = "A aguardar permissão do Shizuku",
    shizukuNotFound = "Shizuku não encontrado",
    shizukuDisabled = "Shizuku desativado",
    shizukuConnecting = "A ligar ao Shizuku...",
    appsDetected = { count -> "$count aplicações detetadas" },
    grantShizukuAccess = "Conceder acesso via Shizuku",
    modeSpeedNormalTitle = "Otimização Rápida",
    modeSpeedNormalDesc = "Otimização baseada na utilização, configuração rápida e desempenho equilibrado.",
    aboutSpeedNormalDesc = "Utiliza o modo speed-profile predefinido do ART: guiado pelo perfil real de utilização da aplicação, compila apenas os trechos \"ativos\" identificados enquanto a usa. Mais rápido de gerar - é o que o próprio Android já faz sozinho em segundo plano normalmente.",
    modeSpeedCompleteTitle = "Otimização Completa",
    modeSpeedCompleteDesc = "Otimização máxima, com tempo de compilação mais longo e melhor desempenho em execução.",
    aboutSpeedCompleteDesc = "Utiliza o modo speed: compilação AOT completa e agressiva, recompila a aplicação inteira de uma vez (não depende do perfil de utilização). Demora mais, mas maximiza o desempenho porque nada fica interpretado/just-in-time depois.",
    modeExtremeTitle = "Otimização Extrema",
    modeExtremeDesc = "O máximo que o Android consegue extrair de performance - compila absolutamente tudo, sem exceção.",
    aboutExtremeDesc = "Usa o modo everything: o filtro de compilação mais agressivo do ART, força a compilação AOT de literalmente todos os métodos, inclusive os que o próprio modo speed normalmente salta (métodos muito grandes, por exemplo). Demora mais do que o modo Completo, mas espreme o último pouco de desempenho possível.",
    optimizeNow = "Otimizar Agora",

    globalStatus = "ESTADO GLOBAL",
    percentCompleted = { pct -> "$pct% Concluído" },
    processing = "A processar",
    paused = "Em pausa",
    stopped = "Parado",
    optimizingCount = { done, total -> "A otimizar $done de $total aplicações..." },
    newOptimization = "Nova Otimização",
    pauseOptimization = "Pausar Otimização",
    startOptimization = "Iniciar Otimização",
    statusOptimized = { mode -> "Otimizado ($mode)" },
    statusSkipped = "Ignorado (já otimizado)",
    statusError = "Erro de compilação",
    statusOptimizing = "A compilar...",
    statusWaiting = "Em fila...",
    statusPending = "A aguardar...",
    appDetailPackage = "Pacote",
    appDetailMode = "Modo utilizado",
    appDetailTimestamp = "Otimizado em",
    appDetailLog = "Resultado do comando (pm compile)",
    appDetailNoLog = "Ainda não foi otimizado - sem resultado de comando para mostrar.",
    appDetailClose = "Fechar",
    selectedCount = { n -> "$n selecionado(s)" },
    cancelSelection = "Cancelar",
    optimizeSelected = { n -> "Otimizar Selecionados ($n)" },
    addToExceptions = "Adicionar à lista de exceções",
    removeFromExceptions = "Remover da lista de exceções",
    excludedLabel = "Não será otimizado",
    exceptionListButton = { n -> "Exceções ($n)" },
    exceptionListTitle = "Lista de Exceções",
    exceptionListEmpty = "Nenhuma aplicação na lista de exceções.",
    removeAction = "Remover",
    addSelectionToExceptions = "Adicionar seleção às exceções",
    removeSelectedExceptions = "Remover Selecionados",
    exceptionSelectedCount = { n -> "$n selecionado(s)" },
    removeSelectionFromList = "Remover da lista",
    restrictedAppsButton = "Aplicações Restritas",
    restrictedAppsCount = { n -> "Aplicações Restritas ($n)" },
    systemAppsButton = "Aplicações do Sistema",
    searchAppsButton = "Pesquisar",
    selectAllButton = "Selecionar tudo",
    deselectAllButton = "Desmarcar tudo",

    settingsTitle = "Definições",
    settingsSubtitle = "Ajuste as preferências do sistema e opções de integração.",
    systemIntegration = "Integração do Sistema",
    shizukuStatus = "Estado do Shizuku",
    shizukuStatusDesc = "Acesso a APIs protegidas do sistema.",
    shizukuActive = "Ativo",
    shizukuInactive = "Inativo",
    shizukuAuthorize = "Autorizar",
    shizukuInstall = "Instalar",
    includeSystemApps = "Incluir aplicações do sistema",
    languageSection = "Idioma",
    langPortuguese = "Português (Brasil)",
    langEnglish = "Inglês",
    langSpanish = "Espanhol",
    langRomanian = "Romeno",
    langFrench = "Francês",
    langChinese = "Chinês",
    langJapanese = "Japonês",
    langKorean = "Coreano",
    langHindi = "Hindi",
    langPortugal = "Português (Portugal)",
    scheduleTitle = "Agendar",
    scheduleSubtitle = "Crie grupos com as aplicações que quiser e programe o horário que preferir para se otimizarem sozinhas.",
    scheduleWarningTitle = "Atenção: depuração sem fios",
    scheduleWarningDesc = "Se ativar o Shizuku por depuração sem fios, os horários podem atrasar quando o telemóvel entra em suspensão profunda (a ligação do Shizuku pode cair). A app tenta novamente automaticamente a cada 15 minutos. Com root ou cabo USB, isto não acontece.",
    scheduleExactAlarmWarningTitle = "Permissão de alarme exato necessária",
    scheduleExactAlarmWarningDesc = "Para os horários funcionarem no minuto certo (não só a cada ~15 min), o Android exige uma permissão extra a partir da versão 12.",
    scheduleExactAlarmWarningButton = "Conceder permissão",
    scheduleGroupsSection = "Grupos",
    scheduleCreateGroupButton = "Criar grupo",
    scheduleGroupsEmpty = "Ainda não há grupos. Crie um com o nome que quiser para começar.",
    scheduleGroupNamePlaceholder = "Escolha um nome para o grupo",
    scheduleAppsCount = { n -> "$n aplicação/aplicações" },
    scheduleListSection = "Horários",
    scheduleCreateButton = "Criar horário",
    scheduleNeedsGroupFirst = "Crie um grupo primeiro para poder agendar um horário.",
    scheduleListEmpty = "Ainda não há horários programados.",
    scheduleEveryDay = "Todos os dias",
    scheduleNamePlaceholder = "Escolha um nome para este horário",
    scheduleTimeLabel = "Hora",
    scheduleDaysLabel = "Dias da semana",
    scheduleDaysHint = "Deixe tudo por marcar para executar todos os dias.",
    scheduleModeLabel = "Modo de otimização",
    scheduleSecondsLabel = "Segundos",
    scheduleEnabledLabel = "Horário ativado",
    scheduleSaveButton = "Guardar horário",
    scheduleHistorySection = "Histórico",
    scheduleHistoryEmpty = "Ainda não há execuções programadas.",
    scheduleHistoryResult = { ok, err -> if (err > 0) "$ok ok, $err erro(s)" else "$ok ok" },
    scheduleClearHistoryButton = "Limpar",
    appearance = "Aparência",
    darkMode = "Modo Escuro",
    lightMode = "Modo Claro",
    aboutSection = "Sobre",
    aboutShizukuTitle = "Shizuku",
    shizukuExplanation = "Permite que o OtimizadorDroid execute operações de otimização avançadas sem precisar de root direto.",
    appVersionLabel = "Versão da aplicação",
    manageInShizukuApp = "Gerir na aplicação Shizuku",
    shizukuBatteryButton = "Isentar bateria para o Shizuku",
    shizukuBatteryDesc = "Em depuração sem fios, o Shizuku pode desligar-se quando o telemóvel entra em suspensão profunda. Isentar também a sua bateria ajuda a manter a ligação.",
    languageMenuDesc = "Escolher o idioma da aplicação",
    appearanceMenuDesc = "Tema, cores e efeitos visuais",
    aboutMenuDesc = "Modos de otimização, Shizuku e versão",
    backAction = "Voltar",
    liquidGlassToggle = "Efeito Vidro",
    liquidGlassDesc = "Fundo animado e vidro translúcido. Desative para um visual mais simples e leve.",
    glassOpacityLabel = { pct -> "Transparência do vidro: $pct%" },
    glassOpacityDesc = "Arraste para deixar os cartões mais transparentes (mais vidro) ou mais sólidos (mais leve para o telemóvel).",
    addAppButton = "Adicionar app",
    addAppDialogTitle = "Encontrar aplicação",
    addAppSearchPlaceholder = "Pesquisar por nome...",
    addAppEmpty = "Nenhuma aplicação encontrada.",
    refreshAppsButton = "Atualizar",
    addAppConfirmButton = { n -> "Adicionar à lista ($n)" },
    completedStatus = "Concluído",
    termsSection = "Termos de Utilização e Responsabilidade",
    termsMenuDesc = "Riscos, limitações e responsabilidade do utilizador",
    termsBody = """O OtimizadorDroid executa operações reais no sistema Android através do Shizuku, incluindo a recompilação de aplicações (pm compile) com privilégios elevados de shell. Ao utilizar esta aplicação, reconhece que:

• As Otimizações Completa e Extrema podem demorar algum tempo e consumir bateria/CPU durante a recompilação - a Extrema especialmente, por recompilar literalmente tudo, sem exceção.
• Embora o Android trate estas operações de forma segura, interromper o processo a meio pode deixar a otimização de uma aplicação temporariamente incompleta (sem dano permanente).
• Excluir uma aplicação do sistema por engano não afeta o seu funcionamento - a exclusão apenas impede a recompilação, nunca desinstala nem desativa nada.
• Esta aplicação não está afiliada à Google, ao Android Open Source Project nem ao projeto Shizuku.
• A utilização é da inteira responsabilidade do utilizador. O programador não se responsabiliza por eventuais instabilidades, lentidão temporária ou qualquer outro efeito secundário resultante da utilização desta aplicação.""",
    termsAcceptButton = "OK, compreendo e aceito",
    termsGateTitle = "Antes de começar",
    debugLogToggle = "Registar registo de depuração",
    debugLogDesc = "Ative antes de reproduzir um problema e desative depois. Depois, utilize \"Exportar registos\" abaixo para guardar tudo num ficheiro .txt.",
    debugLogSection = "Registo de Depuração",
    debugLogMenuDesc = "Ative para diagnosticar problemas e exporte o resultado",
    debugLogRecordingIndicator = "A registar",
    notificationPermissionTitle = "Notificações",
    notificationPermissionDesc = "O OtimizadorDroid executa mesmo a otimização em segundo plano, mesmo com o ecrã desligado. Para que possa acompanhar o progresso, precisamos da sua permissão para mostrar uma notificação.",
    notificationPermissionContinue = "Continuar",
    batteryOptimizationButton = "Otimização de Bateria",
    batteryOptimizationDesc = "Alguns telemóveis (Xiaomi, Samsung, etc.) terminam a aplicação durante a otimização com o ecrã desligado, mesmo com a notificação ativa. Isente aqui para que o processo termine de forma fiável.",
    batteryOptimizationActive = "Ativada",
    batteryOptimizationInactive = "Desativada",
    batteryOptimizationActivate = "Ativar",
    keepScreenOnToggle = "Manter o ecrã ligado durante a otimização",
    keepScreenOnDesc = "O ecrã pode escurecer e parecer desligado depois de alguns segundos, só para poupar bateria - mas o telemóvel não bloqueia nem entra em suspensão profunda de verdade, por isso a otimização continua a funcionar normalmente. Recomendado para telemóveis que não funcionam bem com o ecrã bloqueado. A maioria não precisa disto.",
    keepScreenOnMenuDesc = "Evitar que a otimização pare com o ecrã apagado",
    screenDimDelayLabel = { s -> "Escurecer depois de $s segundos" },
    screenDimDelayDesc = "Depois desse tempo, o ecrã fica preto imediatamente - mas o aparelho continua acordado, sem bloquear nem adormecer de verdade.",
    screenDimOnlyWhileOptimizingWarning = "Atenção: esta funcionalidade só funciona enquanto a aplicação está de facto a otimizar - não mantém o ecrã ligado fora disso.",
    exportLogsButton = "Exportar registo de depuração e erro",
    logsSavedMessage = { filename -> "Registo guardado em $filename" },
    logsSaveFailed = "Não foi possível guardar o registo.",
    exportFolderDefault = "Guarda na pasta Transferências por predefinição.",
    changeDownloadFolderButton = "Mudar a pasta de Transferências",
    exportFolderCustom = { name -> "A guardar em: $name" },
    exportFolderReset = "Repor pasta Transferências predefinida",
    openLogFolderButton = "Abrir pasta do registo",
    privacySection = "Política de Privacidade",
    privacyMenuDesc = "O que a aplicação acede, guarda e nunca partilha",
    privacyBody = """POLÍTICA DE PRIVACIDADE DO OTIMIZADORDROID

1. Dados a que a aplicação acede
O OtimizadorDroid acede à lista de aplicações instaladas no seu telemóvel (nome e identificador de pacote) através do sistema Android, para montar a lista de aplicações que podem ser otimizadas. Também gera e guarda, para cada aplicação, o seu estado de otimização (se já foi compilada, quando, com que modo, e o resultado em texto do comando de compilação).

2. Onde estes dados ficam
Todos os dados acima ficam guardados exclusivamente no seu telemóvel, numa base de dados local e nas preferências próprias da aplicação. O OtimizadorDroid não tem servidor próprio, não solicita permissão de internet e nunca envia automaticamente nenhum destes dados para fora do seu dispositivo.

3. Registo de depuração e registo de erro
Ao ativar manualmente "Registar registo de depuração" (nas Definições), a aplicação passa a registar localmente, num ficheiro de texto, os comandos executados e as suas respostas, incluindo os nomes de pacote das aplicações otimizadas e informações do próprio dispositivo (marca, modelo e versão do Android), apenas para ajudar a diagnosticar problemas específicos desse dispositivo. Da mesma forma, se a aplicação encerrar inesperadamente, um registo técnico do erro é guardado automaticamente num ficheiro local. Estes ficheiros só saem do seu telemóvel se o próprio, manualmente, tocar em exportar e partilhar o ficheiro com alguém - a aplicação nunca os envia sozinha.

4. Partilha com terceiros
O OtimizadorDroid não partilha, vende nem transmite nenhum dos seus dados a terceiros, servidores próprios ou de terceiros, redes publicitárias ou serviços de análise. Não existe nenhuma biblioteca de rastreio, publicidade ou recolha de dados integrada na aplicação.

5. Shizuku
Para realizar a otimização, o OtimizadorDroid liga-se ao Shizuku, um projeto de código aberto de terceiros, não afiliado ao programador desta aplicação. Essa ligação ocorre inteiramente no seu próprio dispositivo, sem envolver a internet, e serve apenas para que o Shizuku execute, com a permissão que lhe concedeu, o comando de otimização solicitado.

6. Permissões da aplicação
Consultar aplicações instaladas (montar a lista), notificações (mostrar o progresso), executar em primeiro plano e impedir que o ecrã se desligue (para que a otimização não seja interrompida), e ignorar a otimização de bateria (opcional, à sua escolha). A aplicação NÃO solicita câmara, microfone, contactos, localização, SMS, chamadas ou internet.

7. Os seus direitos
Como todos os dados ficam apenas no seu telemóvel, tem controlo total: pode limpar a cache/dados da aplicação através das definições do Android a qualquer momento, apagando tudo o que foi guardado localmente. Desinstalar a aplicação remove também todos os dados.

8. Alterações
Esta política pode ser atualizada caso a aplicação passe a aceder a novos dados no futuro; a versão mais recente estará sempre disponível aqui, dentro da aplicação.""",
    dataSafetySection = "Segurança dos Dados",
    dataSafetyBody = """RESUMO DE SEGURANÇA DOS DADOS

• Recolha de dados: o OtimizadorDroid não recolhe nenhum dado pessoal (nome, e-mail, telefone, localização, contactos, fotografias, etc.).

• Dados processados no dispositivo: lista de aplicações instaladas e estado de otimização - processados e guardados apenas localmente, nunca enviados para fora do telemóvel.

• Ligação à internet: a aplicação não solicita permissão de internet e não consegue ligar-se a nenhum servidor.

• Partilha com terceiros: nenhuma. Não existem SDKs de publicidade, análise ou rastreio.

• Encriptação em trânsito: não aplicável, uma vez que nenhum dado é transmitido.

• Eliminação de dados: limpar a cache/dados da aplicação ou desinstalá-la remove tudo de imediato.

• Registos técnicos (depuração/erro): só existem se os ativar manualmente. Quando ativos, também regista as ações realizadas na aplicação (como adicionar/remover aplicações da lista ou das restritas) e informações do próprio dispositivo (marca, modelo e versão do Android), apenas para ajudar a diagnosticar problemas específicos desse dispositivo. Fica guardado localmente, e só sai do dispositivo se o próprio exportar e partilhar o ficheiro.

Este resumo reflete exatamente o comportamento do código da aplicação e pode ser usado como referência ao preencher a secção "Segurança dos dados" da Google Play Console.""",
    shizukuInfoSection = "Sobre o Shizuku",
    shizukuInfoBody = """O QUE É O SHIZUKU

O Shizuku é um projeto de código aberto de terceiros que permite que aplicações comuns executem operações do sistema Android que normalmente exigiriam root - como recompilar aplicações (comando `pm compile`) - utilizando o mesmo nível de acesso que o computador tem quando ligado por ADB.

O OtimizadorDroid NÃO está afiliado, patrocinado ou aprovado pelo projeto Shizuku ou pelos seus programadores. É apenas uma aplicação que integra a API pública do Shizuku para otimizar as suas aplicações sem exigir que o telemóvel tenha root.

Como funciona na prática
1. Instala a aplicação Shizuku separadamente e inicia o seu serviço (geralmente via depuração sem fios/ADB).
2. Concede manualmente permissão ao OtimizadorDroid para usar o Shizuku - essa permissão pode ser revogada a qualquer momento, diretamente na aplicação Shizuku.
3. A partir daí, o OtimizadorDroid pode pedir ao Shizuku para executar o comando `pm compile` nas aplicações que escolher.

Esta ligação ocorre inteiramente no seu dispositivo, sem internet envolvida. O OtimizadorDroid só recebe de volta o resultado em texto desse comando (por exemplo, sucesso ou erro), nada mais.

Responsabilidade
O Shizuku tem o seu próprio código, política de privacidade e termos - recomendamos consultar diretamente o projeto Shizuku para detalhes sobre o seu funcionamento interno. O OtimizadorDroid é responsável apenas pela forma como utiliza a API pública do Shizuku, conforme descrito acima.""",
)

fun stringsFor(languageCode: String): Strings = when (languageCode) {
    "en" -> EnglishStrings
    "es" -> SpanishStrings
    "ro" -> RomanianStrings
    "fr" -> FrenchStrings
    "zh" -> ChineseStrings
    "ja" -> JapaneseStrings
    "ko" -> KoreanStrings
    "hi" -> HindiStrings
    "pt-PT" -> PortugalStrings
    else -> PortugueseStrings
}

val LocalStrings = staticCompositionLocalOf { PortugueseStrings }
