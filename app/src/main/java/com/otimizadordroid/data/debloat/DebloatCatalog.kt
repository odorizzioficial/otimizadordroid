package com.otimizadordroid.data.debloat

/**
 * Risk tier shown as a colored chip on every row of "Desinstalar Apps do Sistema"
 * (see ui.theme.FluxColors for the actual colors). Loosely mirrors the
 * recommended/advanced/expert/unsafe convention used by well-known community
 * debloating tools (Universal Android Debloater, Canta) - not copied from any one
 * of them, just the same sensible idea: let a beginner stick to the green tier and
 * warn everyone else off the red one.
 */
enum class DebloatCategory {
    RECOMMENDED,  // Known bloat - duplicate stores, carrier junk, disabled trackers.
                  // Safe for most people to remove.
    ADVANCED,     // Removable, but you lose a real (if replaceable) feature.
    EXPERT,       // Only remove if you specifically know you don't need it.
    RISKY,        // Removing this can break core phone functions. Locked behind an
                  // explicit warning the user has to confirm (see DebloatRepository).
    UNKNOWN       // Not in our curated list yet - treated as cautiously as EXPERT.
}

/** Outcome of a removal run: how many worked and, for each failure, the app + raw output. */
data class DebloatResult(val removed: Int, val failed: List<Pair<String, String>>)

data class DebloatAppInfo(
    val packageName: String,
    val appName: String,
    val category: DebloatCategory,
    // True for a small, stricter set of packages so essential to the device booting
    // and working that we never let them be removed from here at all, whatever their
    // risk tier - shown with a lock icon instead of a checkbox (see DebloatScreen).
    val isProtected: Boolean = false,
    // False for apps the user installed themselves - listed only so "Apps do sistema" can
    // be switched off, never removable from here (a normal uninstall is the right tool).
    val isSystem: Boolean = true
)

/**
 * Starter curated list of well-known system/OEM package names, hand-picked the same
 * way community debloat lists (Universal Android Debloater, Canta) are built - (complementada por assets/debloat_catalog.tsv, ver load()). Covers the packages people most commonly ask about
 * across stock Android/AOSP, Google, Samsung (One UI), Xiaomi (MIUI/HyperOS) and
 * generic carrier bloat. Anything installed that isn't in this map falls back to
 * [DebloatCategory.UNKNOWN] and is still removable, just treated with the same
 * caution as EXPERT until someone adds it here.
 *
 * This is deliberately NOT exhaustive (a full community list runs into the
 * thousands of entries) - expand it over time as specific packages come up.
 */
object DebloatCatalog {

    private val CATALOG: Map<String, DebloatCategory> = buildMap {
        // ---- Recomendado: bloat conhecido, seguro pra maioria ----
        put("com.facebook.katana", DebloatCategory.RECOMMENDED)
        put("com.facebook.system", DebloatCategory.RECOMMENDED)
        put("com.facebook.services", DebloatCategory.RECOMMENDED)
        put("com.facebook.appmanager", DebloatCategory.RECOMMENDED)
        put("com.google.android.apps.magazines", DebloatCategory.RECOMMENDED) // Google News
        put("com.google.android.apps.tachyon", DebloatCategory.RECOMMENDED)   // Google Meet (antigo Duo)
        put("com.google.android.music", DebloatCategory.RECOMMENDED)
        put("com.google.android.videos", DebloatCategory.RECOMMENDED)
        put("com.google.android.apps.podcasts", DebloatCategory.RECOMMENDED)
        put("com.google.android.apps.wellbeing", DebloatCategory.RECOMMENDED)
        put("com.linkedin.android", DebloatCategory.RECOMMENDED)
        put("com.netflix.partner.activation", DebloatCategory.RECOMMENDED)
        put("com.microsoft.appmanager", DebloatCategory.RECOMMENDED)
        put("com.samsung.android.bixby.agent", DebloatCategory.RECOMMENDED)
        put("com.samsung.android.bixby.wakeup", DebloatCategory.RECOMMENDED)
        put("com.samsung.android.visionintelligence", DebloatCategory.RECOMMENDED)
        put("com.samsung.android.game.gamehome", DebloatCategory.RECOMMENDED)
        put("com.samsung.android.app.spage", DebloatCategory.RECOMMENDED) // Samsung Free
        put("com.miui.miservice", DebloatCategory.RECOMMENDED)
        put("com.miui.msa.global", DebloatCategory.RECOMMENDED) // sistema de anúncios MIUI
        put("com.xiaomi.glgm", DebloatCategory.RECOMMENDED)     // Game Turbo ads
        put("com.mi.globalbrowser", DebloatCategory.RECOMMENDED)
        put("com.motorola.moto", DebloatCategory.RECOMMENDED)
        put("com.motorola.help", DebloatCategory.RECOMMENDED)

        // ---- Avançado: remove uma função real, mas substituível ----
        put("com.android.chrome", DebloatCategory.ADVANCED)
        put("com.google.android.youtube", DebloatCategory.ADVANCED)
        put("com.google.android.apps.maps", DebloatCategory.ADVANCED)
        put("com.google.android.apps.photos", DebloatCategory.ADVANCED)
        put("com.google.android.calendar", DebloatCategory.ADVANCED)
        put("com.google.android.keep", DebloatCategory.ADVANCED)
        put("com.google.android.apps.docs", DebloatCategory.ADVANCED)
        put("com.samsung.android.messaging", DebloatCategory.ADVANCED)
        put("com.samsung.android.calendar", DebloatCategory.ADVANCED)
        put("com.samsung.android.email.provider", DebloatCategory.ADVANCED)
        put("com.samsung.android.video", DebloatCategory.ADVANCED)
        put("com.sec.android.app.myfiles", DebloatCategory.ADVANCED)
        put("com.miui.player", DebloatCategory.ADVANCED)      // Mi Music
        put("com.miui.video", DebloatCategory.ADVANCED)       // Mi Video
        put("com.miui.notes", DebloatCategory.ADVANCED)
        put("com.miui.calculator", DebloatCategory.ADVANCED)
        put("com.mi.android.globalFileexplorer", DebloatCategory.ADVANCED)
        put("com.motorola.camera3", DebloatCategory.ADVANCED)

        // ---- Especialista: só remova se tiver certeza do que faz ----
        put("com.miui.analytics", DebloatCategory.EXPERT)
        put("com.miui.msa.global.ad", DebloatCategory.EXPERT)
        put("com.xiaomi.mipicks", DebloatCategory.EXPERT)      // GetApps
        put("com.xiaomi.market", DebloatCategory.EXPERT)
        put("com.miui.cleanmaster", DebloatCategory.EXPERT)
        put("com.miui.guardprovider", DebloatCategory.EXPERT)
        put("com.samsung.android.rubin.app", DebloatCategory.EXPERT) // Bixby Routines
        put("com.samsung.android.kgclient", DebloatCategory.EXPERT) // Knox Guard
        put("com.samsung.knox.rcp.components", DebloatCategory.EXPERT)
        put("com.sec.android.easyMover.Agent", DebloatCategory.EXPERT)
        put("com.android.hotwordenrollment.okgoogle", DebloatCategory.EXPERT)
        put("com.google.android.as", DebloatCategory.EXPERT) // Android System Intelligence
        put("com.google.android.feedback", DebloatCategory.EXPERT)
        put("com.google.android.partnersetup", DebloatCategory.EXPERT)

        // ---- Arriscado: pode quebrar funções centrais do telefone ----
        put("com.android.systemui", DebloatCategory.RISKY)
        put("com.android.settings", DebloatCategory.RISKY)
        put("com.android.phone", DebloatCategory.RISKY)
        put("com.android.server.telecom", DebloatCategory.RISKY)
        put("com.android.providers.settings", DebloatCategory.RISKY)
        put("com.android.vending", DebloatCategory.RISKY)       // Play Store
        put("com.google.android.gms", DebloatCategory.RISKY)    // Google Play Services
        put("com.google.android.gsf", DebloatCategory.RISKY)    // Google Services Framework
        put("com.google.android.inputmethod.latin", DebloatCategory.RISKY) // Gboard, se for o único teclado
        put("com.google.android.permissioncontroller", DebloatCategory.RISKY)
        put("com.android.systemui.theme", DebloatCategory.RISKY)
        put("com.samsung.android.incallui", DebloatCategory.RISKY)
        put("com.sec.android.app.launcher", DebloatCategory.RISKY) // One UI Home
        put("com.miui.home", DebloatCategory.RISKY)                // MIUI Launcher
        put("com.miui.system", DebloatCategory.RISKY)
        put("com.miui.securitycenter", DebloatCategory.RISKY)

        // ---- Lista ampliada (Samsung, Xiaomi, Google, Motorola, Microsoft e apps comuns de fábrica) ----
        put("com.google.android.apps.youtube.music", DebloatCategory.RECOMMENDED)
        put("com.google.android.apps.subscriptions.red", DebloatCategory.RECOMMENDED)
        put("com.google.android.apps.tasks", DebloatCategory.RECOMMENDED)
        put("com.google.android.projection.gearhead", DebloatCategory.RECOMMENDED)
        put("com.google.android.printservice.recommendation", DebloatCategory.RECOMMENDED)
        put("com.google.android.apps.chromecast.app", DebloatCategory.RECOMMENDED)
        put("com.google.android.apps.searchlite", DebloatCategory.RECOMMENDED)
        put("com.facebook.orca", DebloatCategory.RECOMMENDED)
        put("com.instagram.android", DebloatCategory.RECOMMENDED)
        put("com.microsoft.office.word", DebloatCategory.RECOMMENDED)
        put("com.microsoft.office.excel", DebloatCategory.RECOMMENDED)
        put("com.microsoft.office.powerpoint", DebloatCategory.RECOMMENDED)
        put("com.microsoft.office.officehubrow", DebloatCategory.RECOMMENDED)
        put("com.microsoft.skydrive", DebloatCategory.RECOMMENDED)
        put("com.microsoft.office.outlook", DebloatCategory.RECOMMENDED)
        put("com.skype.raider", DebloatCategory.RECOMMENDED)
        put("com.amazon.mShop.android.shopping", DebloatCategory.RECOMMENDED)
        put("com.amazon.avod.thirdpartyclient", DebloatCategory.RECOMMENDED)
        put("com.spotify.music", DebloatCategory.RECOMMENDED)
        put("com.netflix.mediaclient", DebloatCategory.RECOMMENDED)
        put("com.zhiliaoapp.musically", DebloatCategory.RECOMMENDED)
        put("com.twitter.android", DebloatCategory.RECOMMENDED)
        put("com.booking", DebloatCategory.RECOMMENDED)
        put("com.samsung.android.app.tips", DebloatCategory.RECOMMENDED)
        put("com.samsung.android.arzone", DebloatCategory.RECOMMENDED)
        put("com.samsung.android.ardrawing", DebloatCategory.RECOMMENDED)
        put("com.samsung.android.aremoji", DebloatCategory.RECOMMENDED)
        put("com.samsung.android.stickercenter", DebloatCategory.RECOMMENDED)
        put("com.samsung.android.mdx", DebloatCategory.RECOMMENDED)
        put("com.samsung.android.voc", DebloatCategory.RECOMMENDED)
        put("com.samsung.android.bixby.service", DebloatCategory.RECOMMENDED)
        put("com.samsung.android.bixbyvision.framework", DebloatCategory.RECOMMENDED)
        put("com.samsung.android.themestore", DebloatCategory.RECOMMENDED)
        put("com.samsung.android.app.dressroom", DebloatCategory.RECOMMENDED)
        put("com.sec.android.app.samsungapps", DebloatCategory.RECOMMENDED)
        put("com.samsung.android.livestickers", DebloatCategory.RECOMMENDED)
        put("com.samsung.android.tvplus", DebloatCategory.RECOMMENDED)
        put("com.samsung.android.forest", DebloatCategory.RECOMMENDED)
        put("com.samsung.android.kidsinstaller", DebloatCategory.RECOMMENDED)
        put("com.miui.bugreport", DebloatCategory.RECOMMENDED)
        put("com.miui.hybrid", DebloatCategory.RECOMMENDED)
        put("com.miui.yellowpage", DebloatCategory.RECOMMENDED)
        put("com.miui.fm", DebloatCategory.RECOMMENDED)
        put("com.mi.health", DebloatCategory.RECOMMENDED)
        put("com.miui.android.fashiongallery", DebloatCategory.RECOMMENDED)
        put("com.miui.personalassistant", DebloatCategory.RECOMMENDED)
        put("com.mi.globalminusscreen", DebloatCategory.RECOMMENDED)
        put("com.xiaomi.midrop", DebloatCategory.RECOMMENDED)
        put("com.motorola.genie", DebloatCategory.RECOMMENDED)
        put("com.motorola.motocare", DebloatCategory.RECOMMENDED)
        put("com.android.egg", DebloatCategory.RECOMMENDED)
        put("com.android.bips", DebloatCategory.RECOMMENDED)
        put("com.android.bookmarkprovider", DebloatCategory.RECOMMENDED)
        put("com.android.traceur", DebloatCategory.RECOMMENDED)
        put("com.android.providers.partnerbookmarks", DebloatCategory.RECOMMENDED)
        put("com.android.htmlviewer", DebloatCategory.RECOMMENDED)
        put("com.google.android.googlequicksearchbox", DebloatCategory.ADVANCED)
        put("com.google.android.apps.googleassistant", DebloatCategory.ADVANCED)
        put("com.google.android.apps.bard", DebloatCategory.ADVANCED)
        put("com.google.android.gm", DebloatCategory.ADVANCED)
        put("com.google.android.apps.messaging", DebloatCategory.ADVANCED)
        put("com.google.android.dialer", DebloatCategory.ADVANCED)
        put("com.google.android.contacts", DebloatCategory.ADVANCED)
        put("com.google.android.apps.nbu.files", DebloatCategory.ADVANCED)
        put("com.google.android.apps.walletnfcrel", DebloatCategory.ADVANCED)
        put("com.google.android.marvin.talkback", DebloatCategory.ADVANCED)
        put("com.google.android.tts", DebloatCategory.ADVANCED)
        put("com.google.android.apps.docs.editors.docs", DebloatCategory.ADVANCED)
        put("com.google.android.apps.docs.editors.sheets", DebloatCategory.ADVANCED)
        put("com.google.android.apps.docs.editors.slides", DebloatCategory.ADVANCED)
        put("com.samsung.android.app.sharelive", DebloatCategory.ADVANCED)
        put("com.samsung.android.app.reminder", DebloatCategory.ADVANCED)
        put("com.sec.android.daemonapp", DebloatCategory.ADVANCED)
        put("com.sec.android.app.sbrowser", DebloatCategory.ADVANCED)
        put("com.samsung.android.app.notes", DebloatCategory.ADVANCED)
        put("com.sec.android.gallery3d", DebloatCategory.ADVANCED)
        put("com.sec.android.app.camera", DebloatCategory.ADVANCED)
        put("com.samsung.android.dialer", DebloatCategory.ADVANCED)
        put("com.samsung.android.contacts", DebloatCategory.ADVANCED)
        put("com.samsung.android.app.contacts", DebloatCategory.ADVANCED)
        put("com.sec.android.app.voicenote", DebloatCategory.ADVANCED)
        put("com.sec.android.app.clockpackage", DebloatCategory.ADVANCED)
        put("com.miui.gallery", DebloatCategory.ADVANCED)
        put("com.miui.weather2", DebloatCategory.ADVANCED)
        put("com.miui.compass", DebloatCategory.ADVANCED)
        put("com.miui.screenrecorder", DebloatCategory.ADVANCED)
        put("com.xiaomi.scanner", DebloatCategory.ADVANCED)
        put("com.miui.mishare.connectivity", DebloatCategory.ADVANCED)
        put("com.android.stk", DebloatCategory.ADVANCED)
        put("com.android.storagemanager", DebloatCategory.ADVANCED)
        put("com.android.calculator2", DebloatCategory.ADVANCED)
        put("com.android.deskclock", DebloatCategory.ADVANCED)
        put("com.android.gallery3d", DebloatCategory.ADVANCED)
        put("com.android.soundrecorder", DebloatCategory.ADVANCED)
        put("com.android.calendar", DebloatCategory.ADVANCED)
        put("com.android.email", DebloatCategory.ADVANCED)
        put("com.android.camera2", DebloatCategory.ADVANCED)
        put("com.android.mms", DebloatCategory.ADVANCED)
        put("com.android.contacts", DebloatCategory.ADVANCED)
        put("com.android.dreams.basic", DebloatCategory.ADVANCED)
        put("com.android.dreams.phototable", DebloatCategory.ADVANCED)
        put("com.google.android.apps.turbo", DebloatCategory.EXPERT)
        put("com.google.ar.core", DebloatCategory.EXPERT)
        put("com.samsung.android.da.daagent", DebloatCategory.EXPERT)
        put("com.samsung.android.app.routines", DebloatCategory.EXPERT)
        put("com.xiaomi.joyose", DebloatCategory.EXPERT)
        put("com.miui.cloudservice", DebloatCategory.EXPERT)
        put("com.xiaomi.account", DebloatCategory.EXPERT)
        put("com.xiaomi.payment", DebloatCategory.EXPERT)
        put("com.miui.contentcatcher", DebloatCategory.EXPERT)
        put("com.miui.catcherpatch", DebloatCategory.EXPERT)
        put("com.xiaomi.xmsf", DebloatCategory.EXPERT)
        put("com.android.printspooler", DebloatCategory.EXPERT)
        put("com.android.wallpaperbackup", DebloatCategory.EXPERT)
        put("com.android.cellbroadcastreceiver", DebloatCategory.EXPERT)
        put("com.android.managedprovisioning", DebloatCategory.EXPERT)
        put("com.android.documentsui", DebloatCategory.EXPERT)
        put("com.android.providers.contacts", DebloatCategory.RISKY)
        put("com.android.providers.media", DebloatCategory.RISKY)
        put("com.android.providers.downloads", DebloatCategory.RISKY)
        put("com.android.bluetooth", DebloatCategory.RISKY)
        put("com.android.nfc", DebloatCategory.RISKY)
        put("com.android.inputmethod.latin", DebloatCategory.RISKY)
        put("com.android.keychain", DebloatCategory.RISKY)
        put("com.android.certinstaller", DebloatCategory.RISKY)
        put("com.android.shell", DebloatCategory.RISKY)
        put("com.android.externalstorage", DebloatCategory.RISKY)
        put("com.android.mtp", DebloatCategory.RISKY)
        put("com.android.location.fused", DebloatCategory.RISKY)
        put("com.android.networkstack", DebloatCategory.RISKY)

    }


    /** Apps do sistema vistos como "Recomendado" no Canta (lidos de gravações de tela). Têm prioridade sobre tudo. */
    private val CANTA_RECOMMENDED: Set<String> = setOf(
        "com.sec.hearingadjust",
        "com.samsung.android.beaconmanager",
        "com.sec.android.easyMover.Agent",
        "com.android.egg",
        "com.samsung.android.app.omcagent",
        "com.samsung.android.app.updatecenter",
        "com.samsung.android.bixby.wakeup",
        "com.samsung.android.bixby.agent",
        "com.samsung.android.bixbyvision.framework",
        "com.samsung.android.authfw",
        "com.samsung.android.bbc.bbcagent",
        "com.samsung.android.rampart",
        "com.sec.android.app.bluetoothagent",
        "com.samsung.android.easysetup",
        "com.samsung.android.fmm",
        "com.sec.android.CcInfo",
        "com.samsung.android.mdecservice",
        "com.sec.android.app.chromecustomizations",
        "com.sec.android.daemonapp",
        "com.android.hotwordenrollment.okgoogle",
        "com.android.hotwordenrollment.xgoogle",
        "com.android.microdroid.empty_payload",
        "com.android.providers.partnerbookmarks",
        "com.android.theme.font.notoserifsource",
        "com.android.traceur",
        "com.facebook.appmanager",
        "com.facebook.services",
        "com.facebook.system",
        "com.google.ambient.streaming",
        "com.google.android.adservices.api",
        "com.google.android.apps.aiwallpapers",
        "com.google.android.apps.accessibility.voiceaccess",
        "com.google.android.apps.bard",
        "com.google.android.apps.maps",
        "com.google.android.apps.photos",
        "com.google.android.apps.restore",
        "com.google.android.apps.tachyon",
        "com.google.android.as.oss",
        "com.google.android.federatedcompute",
        "com.google.android.feedback",
        "com.google.android.gms.location.history",
        "com.google.android.gms.supervision",
        "com.google.android.ondevicepersonalization.services",
        "com.google.android.overlay.modules.healthfitness.forframework",
        "com.google.android.youtube",
        "com.google.ar.core",
        "com.google.mainline.adservices",
        "com.hiya.star",
        "com.knox.vpn.proxyhandler",
        "com.microsoft.appmanager",
        "com.monotype.android.font.samsungone",
        "com.monotype.android.font.foundation",
        "com.mygalaxy.service",
        "com.qti.qcc",
        "com.qti.snapdragon.qdcm_ff",
        "com.qualcomm.location",
        "com.samsung.aasaservice",
        "com.samsung.android.aircommandmanager",
        "com.samsung.android.allshare.service.mediashare",
        "com.samsung.android.app.camera.sticker.facearavatar.preload",
        "com.samsung.android.app.clipboardedge",
        "com.samsung.android.app.earphonetypec",
        "com.samsung.android.app.parentalcare",
        "com.samsung.android.app.sharelive",
        "com.samsung.android.app.sketchbook",
        "com.samsung.android.app.taskedge",
        "com.samsung.android.app.telephonyui.esimclient",
        "com.samsung.android.app.watchmanagerstub",
        "com.samsung.android.aremoji",
        "com.samsung.android.cameraxservice",
        "com.samsung.android.carkey",
        "com.samsung.android.coldwalletservice",
        "com.samsung.android.da.daagent",
        "com.samsung.android.dbsc",
        "com.samsung.android.dkey",
        "com.samsung.android.dsms",
        "com.samsung.android.fast",
        "com.samsung.android.game.gametools",
        "com.samsung.android.game.gos",
        "com.samsung.android.hdmapp",
        "com.samsung.android.hwresourceshare.storage",
        "com.samsung.android.inputshare",
        "com.samsung.android.ipsgeofence",
        "com.samsung.android.kidsinstaller",
        "com.samsung.android.knox.analytics.uploader",
        "com.samsung.android.knox.containercore",
        "com.samsung.android.knox.kpecore",
        "com.samsung.android.knox.pushmanager",
        "com.samsung.android.knox.zt.framework",
        "com.samsung.android.knoxattestation",
        "com.samsung.android.mapsagent",
        "com.samsung.android.mcfds",
        "com.samsung.android.mdx",
        "com.samsung.android.mdx.kit",
        "com.samsung.android.mocca",
        "com.samsung.android.networkdiagnostic",
        "com.samsung.android.privateaccesstokens",
        "com.samsung.android.rubin.app",
        "com.samsung.android.samsungpassautofill",
        "com.samsung.android.samsungpositioning",
        "com.samsung.android.scloud",
        "com.samsung.android.sdk.handwriting",
        "com.samsung.android.sdm.config",
        "com.samsung.android.server.wifi.mobilewips",
        "com.samsung.android.service.peoplestripe",
        "com.samsung.android.service.stplatform",
        "com.samsung.android.shortcutbackupservice",
        "com.samsung.android.smartcallprovider",
        "com.samsung.android.smartsuggestions",
        "com.samsung.android.smartswitchassistant",
        "com.samsung.android.spay",
        "com.samsung.android.spayfw",
        "com.samsung.android.stickercenter",
        "com.samsung.android.svcagent",
        "com.samsung.android.vtcamerasettings",
        "com.samsung.android.wallpaper.live",
        "com.samsung.crane",
        "com.samsung.faceservice",
        "com.samsung.gpuwatchapp",
        "com.samsung.ipservice",
        "com.samsung.knox.securefolder",
        "com.samsung.safetyinformation",
        "com.samsung.sait.sohservice",
        "com.sec.android.RilServiceModeApp",
        "com.sec.android.app.billing",
        "com.sec.android.app.factorykeystring",
        "com.sec.android.app.hwmoduletest",
        "com.sec.android.app.magnifier",
        "com.sec.android.app.parser",
        "com.sec.android.app.quicktool",
        "com.sec.android.app.servicemodeapp",
        "com.sec.android.app.setupwizardlegalprovider",
        "com.sec.android.app.soundalive",
        "com.sec.android.app.ve.vebgm",
        "com.sec.android.app.volumemonitorprovider",
        "com.sec.android.app.wlantest",
        "com.sec.android.easyonehand",
        "com.sec.android.iaft",
        "com.sec.android.usermanual",
        "com.sec.android.widgetapp.easymodecontactswidget",
        "com.sec.app.RilErrorNotifier",
        "com.sec.bcservice",
        "com.sec.beservice",
        "com.sec.enterprise.knox.cloudmdm.smdms",
        "com.sec.epdgtestapp",
        "com.sec.facatfunction",
        "com.sec.factory.camera",
        "com.sec.imslogger",
        "com.sec.location.nfwlocationprivacy",
        "com.sec.location.nsflp2",
        "com.sec.modem.settings",
        "com.sec.spp.push",
        "com.sec.vsim.ericssonnsds.webapp",
        "com.sem.factoryapp",
        "com.skms.android.agent",
        "com.wsomacp"
    )

    @Volatile private var external: Map<String, DebloatCategory> = emptyMap()

    /**
     * Carrega assets/debloat_catalog.tsv (pacote<TAB>R|A|E|U), gerado a partir das listas
     * públicas Universal Android Debloater Next Generation (GPL-3.0, a mesma lista usada
     * pelo Canta) e do App Manager (GPL-3.0 / Apache-2.0). Cobre Samsung, Xiaomi, Motorola,
     * Google, operadoras etc.
     */
    fun load(context: android.content.Context) {
        if (external.isNotEmpty()) return
        try {
            val map = HashMap<String, DebloatCategory>(8192)
            context.assets.open("debloat_catalog.tsv").bufferedReader().useLines { lines ->
                for (line in lines) {
                    val t = line.indexOf('\t')
                    if (t <= 0 || t + 1 >= line.length) continue
                    val cat = when (line[t + 1]) {
                        'R' -> DebloatCategory.RECOMMENDED
                        'A' -> DebloatCategory.ADVANCED
                        'E' -> DebloatCategory.EXPERT
                        'U' -> DebloatCategory.RISKY
                        else -> continue
                    }
                    map[line.substring(0, t)] = cat
                }
            }
            external = map
        } catch (_: Exception) { }
    }

    fun categoryFor(packageName: String): DebloatCategory =
        if (packageName in CANTA_RECOMMENDED) DebloatCategory.RECOMMENDED
        else external[packageName] ?: CATALOG[packageName] ?: DebloatCategory.UNKNOWN

    /** Packages that are never removable from this screen, no matter the risk tier or
     *  whether "Arriscado" has been unlocked - the small core the phone can't boot or
     *  run normally without. Everything else RISKY-tagged above can still be removed
     *  after the explicit warning; this set is the one line DebloatRepository itself
     *  also refuses to cross, not just the UI. */
    private val PROTECTED_PACKAGES: Set<String> = setOf(
        "android",
        "com.android.systemui",
        "com.android.settings",
        "com.android.providers.settings",
        "com.android.phone",
        "com.android.server.telecom",
        "com.android.providers.telephony",
        "com.android.packageinstaller",
        "com.google.android.packageinstaller",
        "com.android.launcher3",
        "com.sec.android.app.launcher",
        "com.miui.home",
        "com.samsung.android.incallui",
        "com.samsung.accessibility",
        "com.android.inputmethod.latin"
    )

    fun isProtected(packageName: String): Boolean = packageName in PROTECTED_PACKAGES
}
