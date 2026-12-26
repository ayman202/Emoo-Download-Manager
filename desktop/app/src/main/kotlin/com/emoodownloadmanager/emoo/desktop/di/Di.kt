package com.emoodownloadmanager.emoo.desktop.di

import com.emoodownloadmanager.emoo.github.GithubApi
import com.emoodownloadmanager.emoo.UpdateDownloadLocationProvider
import com.emoodownloadmanager.emoo.UpdateManager
import com.emoodownloadmanager.emoo.desktop.DesktopAddDownloadDialogManager
import com.emoodownloadmanager.emoo.desktop.AppArguments
import com.emoodownloadmanager.emoo.integration.IntegrationHandler
import com.emoodownloadmanager.emoo.desktop.AppComponent
import com.emoodownloadmanager.emoo.desktop.DesktopDownloadDialogManager
import com.emoodownloadmanager.emoo.shared.pagemanager.EditDownloadDialogManager
import com.emoodownloadmanager.emoo.shared.pagemanager.FileChecksumDialogManager
import com.emoodownloadmanager.emoo.shared.pagemanager.NotificationSender
import com.emoodownloadmanager.emoo.shared.pagemanager.PerHostSettingsPageManager
import com.emoodownloadmanager.emoo.shared.pagemanager.QueuePageManager
import com.emoodownloadmanager.emoo.shared.util.SharedConstants
import com.emoodownloadmanager.emoo.desktop.PowerActionManager
import com.emoodownloadmanager.emoo.desktop.actions.onevennts.DesktopOnDownloadCompletionActionProvider
import com.emoodownloadmanager.emoo.desktop.actions.onevennts.DesktopOnQueueEventActionProvider
import com.emoodownloadmanager.emoo.desktop.integration.IntegrationHandlerImp
import com.emoodownloadmanager.emoo.desktop.pages.category.DesktopCategoryDialogManager
import com.emoodownloadmanager.emoo.desktop.pages.settings.FontManager
import com.emoodownloadmanager.emoo.shared.ui.theme.ThemeManager
import com.emoodownloadmanager.emoo.downloader.queue.QueueManager
import com.emoodownloadmanager.emoo.desktop.repository.AppRepository
import com.emoodownloadmanager.emoo.desktop.storage.*
import com.emoodownloadmanager.emoo.shared.util.ui.icon.MyIcons
import com.emoodownloadmanager.emoo.shared.util.ui.theme.ISystemThemeDetector
import com.emoodownloadmanager.emoo.desktop.utils.*
import com.emoodownloadmanager.emoo.desktop.nativemessaging.NativeMessaging
import com.emoodownloadmanager.emoo.desktop.utils.proxy.AutoConfigurableProxyProviderForDesktop
import com.emoodownloadmanager.emoo.desktop.utils.proxy.DesktopSystemProxySelectorProvider
import com.emoodownloadmanager.emoo.desktop.utils.proxy.ProxyCachingConfig
import com.emoodownloadmanager.emoo.desktop.utils.renderapi.CustomRenderApi
import com.emoodownloadmanager.emoo.integration.model.HLSDownloadCredentialsFromIntegration
import com.emoodownloadmanager.emoo.integration.model.HttpDownloadCredentialsFromIntegration
import com.emoodownloadmanager.emoo.integration.model.IDownloadCredentialsFromIntegration
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.emoodownloadmanager.emoo.downloader.DownloadManagerMinimalControl
import com.emoodownloadmanager.emoo.downloader.DownloadSettings
import com.emoodownloadmanager.emoo.downloader.connection.HttpDownloaderClient
import com.emoodownloadmanager.emoo.downloader.connection.OkHttpHttpDownloaderClient
import com.emoodownloadmanager.emoo.downloader.db.*
import com.emoodownloadmanager.emoo.downloader.monitor.DownloadMonitor
import com.emoodownloadmanager.emoo.downloader.utils.IDiskStat
import com.emoodownloadmanager.emoo.integration.Integration
import com.emoodownloadmanager.emoo.resources.EmooDMLanguageResources
import com.emoodownloadmanager.emoo.shared.IApplicationBackgroundTracker
import com.emoodownloadmanager.emoo.shared.downloaderinui.DownloaderInUiRegistry
import com.emoodownloadmanager.emoo.shared.downloaderinui.hls.HLSDownloaderInUi
import com.emoodownloadmanager.emoo.shared.downloaderinui.http.HttpDownloaderInUi
import com.emoodownloadmanager.emoo.shared.pagemanager.SettingsPageManager
import com.emoodownloadmanager.emoo.shared.platformApplicationBackgroundTracker
import com.emoodownloadmanager.emoo.shared.repository.BaseAppRepository
import com.emoodownloadmanager.emoo.shared.storage.appsettings.BaseAppSettingsStorage
import com.emoodownloadmanager.emoo.shared.storage.DnsSettings
import com.emoodownloadmanager.emoo.shared.storage.ExtraDownloadSettingsStorage
import com.emoodownloadmanager.emoo.shared.storage.ExtraQueueSettingsStorage
import com.emoodownloadmanager.emoo.shared.storage.IDNSSettingsStorage
import com.emoodownloadmanager.emoo.shared.storage.IExtraDownloadSettingsStorage
import com.emoodownloadmanager.emoo.shared.storage.IExtraQueueSettingsStorage
import com.emoodownloadmanager.emoo.shared.storage.ISelectQueueStorage
import com.emoodownloadmanager.emoo.shared.storage.PerHostSettingsDatastoreStorage
import com.emoodownloadmanager.emoo.shared.storage.ProxyDatastoreStorage
import com.emoodownloadmanager.emoo.shared.storage.SelectQueueSettings
import com.emoodownloadmanager.emoo.shared.storage.appsettings.DesktopSettingsSchema
import com.emoodownloadmanager.emoo.shared.storage.impl.DNSStorage
import com.emoodownloadmanager.emoo.shared.storage.impl.SelectQueueStorage
import com.emoodownloadmanager.emoo.shared.ui.theme.ThemeSettingsStorage
import com.emoodownloadmanager.emoo.shared.ui.widget.NotificationManager
import com.emoodownloadmanager.emoo.shared.updater.UpdateDownloaderViaDownloadSystem
import com.emoodownloadmanager.emoo.shared.util.AppVersion
import com.emoodownloadmanager.emoo.shared.util.DefinedPaths
import com.emoodownloadmanager.emoo.shared.util.DesktopDiskStat
import com.emoodownloadmanager.emoo.shared.util.DesktopSystemThemeDetector
import com.emoodownloadmanager.emoo.shared.util.SizeAndSpeedUnitProvider
import com.emoodownloadmanager.emoo.shared.util.UserAgentProviderFromSettings
import com.emoodownloadmanager.emoo.shared.util.*
import com.emoodownloadmanager.emoo.updateapplier.DesktopDirectLinkUpdateApplier
import com.emoodownloadmanager.emoo.updateapplier.UpdateApplier
import com.emoodownloadmanager.emoo.downloader.DownloadManager
import kotlinx.coroutines.*
import kotlinx.serialization.json.Json
import okhttp3.Dispatcher
import okhttp3.OkHttpClient
import org.koin.core.component.KoinComponent
import org.koin.core.context.startKoin
import org.koin.dsl.bind
import org.koin.dsl.module
import com.emoodownloadmanager.emoo.updatechecker.GithubUpdateChecker
import com.emoodownloadmanager.emoo.updatechecker.UpdateChecker
import com.emoodownloadmanager.emoo.util.AppVersionTracker
import com.emoodownloadmanager.emoo.shared.util.appinfo.PreviousVersion
import com.emoodownloadmanager.emoo.shared.util.autoremove.RemovedDownloadsFromDiskTracker
import com.emoodownloadmanager.emoo.shared.util.category.*
import com.emoodownloadmanager.emoo.shared.util.di.BaseOKHttpClientQualifier
import com.emoodownloadmanager.emoo.shared.util.dns.AppDns
import com.emoodownloadmanager.emoo.shared.util.dns.DnsOptionProvider
import com.emoodownloadmanager.emoo.shared.util.downloaderror.DownloadErrorMapperRegistryFactory
import com.emoodownloadmanager.emoo.shared.util.downloaderror.faileddownloads.FailedDownloadErrorStorageInMemory
import com.emoodownloadmanager.emoo.shared.util.downloaderror.faileddownloads.FailedDownloads
import com.emoodownloadmanager.emoo.shared.util.downloaderror.faileddownloads.IFailedDownloadErrorStorage
import com.emoodownloadmanager.emoo.shared.util.keepawake.KeepAwakeManager
import com.emoodownloadmanager.emoo.shared.util.keepawake.platformKeepAwake
import com.emoodownloadmanager.emoo.shared.util.notification.INotificationSettingsStorage
import com.emoodownloadmanager.emoo.shared.util.ondownloadcompletion.OnDownloadCompletionActionProvider
import com.emoodownloadmanager.emoo.shared.util.ondownloadcompletion.OnDownloadCompletionActionRunner
import com.emoodownloadmanager.emoo.shared.util.onqueuecompletion.OnQueueEventActionRunner
import com.emoodownloadmanager.emoo.shared.util.onqueuecompletion.OnQueueCompletionActionProvider
import com.emoodownloadmanager.emoo.shared.util.perhostsettings.IPerHostSettingsStorage
import com.emoodownloadmanager.emoo.shared.util.perhostsettings.PerHostSettingsItem
import com.emoodownloadmanager.emoo.shared.util.perhostsettings.PerHostSettingsManager
import com.emoodownloadmanager.emoo.shared.util.ui.IMyIcons
import com.emoodownloadmanager.emoo.shared.util.proxy.IProxyStorage
import com.emoodownloadmanager.emoo.shared.util.proxy.ProxyData
import com.emoodownloadmanager.emoo.shared.util.proxy.ProxyManager
import com.emoodownloadmanager.emoo.shared.util.systemusage.SystemUsageMonitor
import com.emoodownloadmanager.emoo.shared.util.systemusage.platformSystemUsageMonitor
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.emoodownloadmanager.emoo.downloader.DownloaderRegistry
import com.emoodownloadmanager.emoo.downloader.connection.UserAgentProvider
import com.emoodownloadmanager.emoo.downloader.connection.proxy.AutoConfigurableProxyProvider
import com.emoodownloadmanager.emoo.downloader.connection.proxy.ProxyStrategyProvider
import com.emoodownloadmanager.emoo.downloader.connection.proxy.SystemProxySelectorProvider
import com.emoodownloadmanager.emoo.downloader.downloaditem.DownloadJob
import com.emoodownloadmanager.emoo.downloader.downloaditem.IDownloadCredentials
import com.emoodownloadmanager.emoo.downloader.downloaditem.IDownloadItem
import com.emoodownloadmanager.emoo.downloader.downloaditem.hls.HLSDownloader
import com.emoodownloadmanager.emoo.downloader.downloaditem.http.HttpDownloadCredentials
import com.emoodownloadmanager.emoo.downloader.downloaditem.http.HttpDownloadItem
import com.emoodownloadmanager.emoo.downloader.downloaditem.http.HttpDownloader
import com.emoodownloadmanager.emoo.downloader.monitor.DownloadItemStateFactory
import com.emoodownloadmanager.emoo.downloader.monitor.IDownloadMonitor
import com.emoodownloadmanager.emoo.downloader.queue.ManualDownloadQueue
import com.emoodownloadmanager.emoo.downloader.utils.EmptyFileCreator
import com.emoodownloadmanager.emoo.util.compose.IIconResolver
import com.emoodownloadmanager.emoo.util.compose.localizationmanager.LanguageManager
import com.emoodownloadmanager.emoo.util.compose.localizationmanager.LanguageSourceProvider
import com.emoodownloadmanager.emoo.util.compose.localizationmanager.LanguageStorage
import com.emoodownloadmanager.emoo.util.config.datastore.createSchemaBasedDatastore
import com.emoodownloadmanager.emoo.util.config.datastore.kotlinxSerializationDataStore
import com.emoodownloadmanager.emoo.util.startup.AbstractStartupManager
import com.emoodownloadmanager.emoo.util.startup.Startup
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import okhttp3.Protocol
import okhttp3.internal.tls.OkHostnameVerifier
import com.emoodownloadmanager.emoo.desktop.ytdlp.FfmpegMuxer
import com.emoodownloadmanager.emoo.desktop.ytdlp.VideoDownloadService
import com.emoodownloadmanager.emoo.desktop.ytdlp.YtDlpClient
import com.emoodownloadmanager.emoo.desktop.ytdlp.YtDlpToolManager
import com.emoodownloadmanager.emoo.desktop.ytdlp.YtDlpDownloadRunner
import com.emoodownloadmanager.emoo.desktop.ytdlp.YtDlpDownloader
import com.emoodownloadmanager.emoo.desktop.ytdlp.YtDlpDownloaderInUi


val downloaderModule = module {
    single<IDownloadQueueDatabase> {
        val definedPaths = get<DefinedPaths>()

        DownloadQueueFileStorageDatabase(
            queueFolder = get<DownloadFoldersRegistry>().registerAndGet(
                definedPaths.queuesDir
            ),
            fileSaver = get(),
        )
    }
    single<IDownloadListDb> {
        val definedPaths = get<DefinedPaths>()
        DownloadListFileStorage(
            downloadListFolder = get<DownloadFoldersRegistry>().registerAndGet(
                definedPaths.downloadListDir
            ),
            fileSaver = get(),
        )
    }
    single {
        TransactionalFileSaver(get())
    }
    single<IDownloadPartListDb> {
        val definedPaths = get<DefinedPaths>()
        PartListFileStorage(
            get<DownloadFoldersRegistry>().registerAndGet(
                definedPaths.partsDir
            ),
            get()
        )
    }
    single<IDiskStat> {
        DesktopDiskStat()
    }
    single<ISystemThemeDetector> {
        DesktopSystemThemeDetector()
    }
    single {
        QueueManager(get(), get())
    }
    single {
        DownloadFoldersRegistry()
    }
    single {
        DownloadSettings(
            8,
        )
    }
    single {
        ProxyManager(
            get()
        )
    }.bind<ProxyStrategyProvider>()
    single {
        ProxyCachingConfig.default()
    }
    single<AutoConfigurableProxyProvider> {
        AutoConfigurableProxyProviderForDesktop(get())
    }
    single<SystemProxySelectorProvider> {
        DesktopSystemProxySelectorProvider(get())
    }
    single<UserAgentProvider> {
        UserAgentProviderFromSettings(get())
    }
    single<HttpDownloaderClient> {
        OkHttpHttpDownloaderClient(
            get(),
            get(),
            get(),
            get(),
            get(),
        )
    }
    single {
        val downloadSettings: DownloadSettings = get()
        EmptyFileCreator(
            diskStat = get(),
            useSparseFile = { downloadSettings.useSparseFileAllocation }
        )
    }
    single {
        HLSDownloader(inject())
    }
    single {
        HLSDownloaderInUi(get(), get())
    }
    single {
        HttpDownloader(inject())
    }
    single {
        HttpDownloaderInUi(get(), get())
    }

    single {
        YtDlpDownloader(inject())
    }
    single {
        YtDlpDownloaderInUi(get())
    }
    single {
        DownloaderInUiRegistry().apply {
            add(get<HttpDownloaderInUi>())
            add(get<HLSDownloaderInUi>())
            add(get<YtDlpDownloaderInUi>())
        }
    }.bind<DownloadItemStateFactory<IDownloadItem, DownloadJob>>()
    single {
        DownloaderRegistry().apply {
            add(get<HttpDownloader>())
            add(get<HLSDownloader>())
            add(get<YtDlpDownloader>())
        }
    }
    single {
        val definedPaths = get<DefinedPaths>()
        DownloadManager(
            get(),
            get(),
            get(),
            get(),
            get(),
            get<DownloadFoldersRegistry>().registerAndGet(
                definedPaths.downloadDataDir
            )
        )
    }.bind(DownloadManagerMinimalControl::class)
    single {
        ManualDownloadQueue(get(), get())
    }
    single<IDownloadMonitor> {
        DownloadMonitor(
            downloadManager = get(),
            manualDownloadQueue = get(),
            downloadItemStateFactory = inject(),
        )
    }
}
val downloadSystemModule = module {
    single {
        val definedPaths = get<DefinedPaths>()
        get<DownloadFoldersRegistry>().registerAndGet(definedPaths.categoriesDir)
        CategoryFileStorage(
            file = definedPaths.categoriesFile.toFile(),
            fileSaver = get()
        )
    }.bind<CategoryStorage>()
    single {
        FileIconProviderUsingCategoryIcons(
            get(),
            get(),
            get(),
            get(),
        )
    }.bind<FileIconProvider>()
    single {
        DefaultCategories(
            icons = get(),
            getDefaultDownloadFolder = {
                get<AppSettingsStorage>().defaultDownloadFolder.value
            }
        )
    }
    single {
        DownloadManagerCategoryItemProvider(get())
    }.bind<ICategoryItemProvider>()
    single {
        CategoryManager(
            categoryStorage = get(),
            scope = get(),
            defaultCategoriesFactory = get(),
            categoryItemProvider = get(),
        )
    }

    single {
        DownloadSystem(
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
        )
    }
    single {
        val definedPaths = get<DefinedPaths>()
        val extraDownloadSettingsStorageFolder = get<DownloadFoldersRegistry>().registerAndGet(
            definedPaths.extraDownloadSettings
        )
        ExtraDownloadSettingsStorage(
            extraDownloadSettingsStorageFolder,
            get(),
            DesktopExtraDownloadItemSettings
        )
    }.bind<IExtraDownloadSettingsStorage<*>>()
    single {
        val definedPaths = get<DefinedPaths>()
        val extraQueueSettingsStorageFolder = get<DownloadFoldersRegistry>().registerAndGet(
            definedPaths.extraQueueSettings
        )
        ExtraQueueSettingsStorage(
            extraQueueSettingsStorageFolder,
            get(),
            DesktopExtraQueueSettings
        )
    }.apply {
        bind<IExtraQueueSettingsStorage<*>>()
    }
    single<OnDownloadCompletionActionProvider> {
        DesktopOnDownloadCompletionActionProvider(get())
    }
    single<OnQueueCompletionActionProvider> {
        DesktopOnQueueEventActionProvider(get())
    }
    single {
        OnDownloadCompletionActionRunner(
            downloadManagerMinimalControl = get(),
            scope = get(),
            onDownloadCompletionActionProvider = get(),
        )
    }
    single {
        OnQueueEventActionRunner(
            queueManager = get(),
            scope = get(),
            onQueueCompletionActionProvider = get(),
        )
    }
}
val coroutineModule = module {
    single {
        CoroutineScope(SupervisorJob())
    }
}
val jsonModule = module {
    single {
        val downloaderRegistry: DownloaderRegistry by inject()
        Json {
            this.encodeDefaults = true
            this.prettyPrint = true
            this.ignoreUnknownKeys = true
            this.serializersModule = SerializersModule {
                polymorphic(IDownloadItem::class) {
                    downloaderRegistry.getAll().forEach {
                        subclass(it.downloadItemClass, it.downloadItemSerializer)
                    }
                    defaultDeserializer {
                        HttpDownloadItem.serializer()
                    }
                }
                polymorphic(IDownloadCredentials::class) {
                    downloaderRegistry.getAll().forEach {
                        subclass(it.downloadCredentialsClass, it.downloadCredentialsSerializer)
                    }
                    defaultDeserializer {
                        HttpDownloadCredentials.serializer()
                    }
                }
                // TODO remove this later
                polymorphic(IDownloadCredentialsFromIntegration::class) {
                    subclass(
                        HttpDownloadCredentialsFromIntegration::class,
                        HttpDownloadCredentialsFromIntegration.serializer()
                    )
                    subclass(
                        HLSDownloadCredentialsFromIntegration::class,
                        HLSDownloadCredentialsFromIntegration.serializer()
                    )
                    defaultDeserializer {
                        HttpDownloadCredentialsFromIntegration.serializer()
                    }
                }
            }
        }
    }
}
val integrationModule = module {
    single<IntegrationHandler> {
        IntegrationHandlerImp()
    }
    single {
        Integration(get(), get(), get(), AppInfo.isInDebugMode())
    }

    single { YtDlpToolManager(AppInfo.dataDir.resolve("tools")) }
    single { YtDlpClient(get()) }
    single { FfmpegMuxer(get()) }
    single {
        VideoDownloadService(
            scope = get(),
            downloadSystem = get(),
            integrationHandler = get(),
            ytDlpClient = get(),
            muxer = get(),
            streamRunner = get(),
            defaultFolder = { get<AppRepository>().saveLocation.value },
            stateFile = AppInfo.dataDir.resolve("video-jobs.json"),
            tempRoot = AppInfo.dataDir.resolve("video-temp"),
        )
    }

    single { YtDlpDownloadRunner(get()) }
}
val updaterModule = module {
    single {
        val definedPaths = get<DefinedPaths>()
        UpdateDownloadLocationProvider {
            definedPaths.updateDownloadLocation.toFile()
        }
    }
    single<UpdateApplier> {
        val definedPaths = get<DefinedPaths>()
        definedPaths.updateDownloadLocation
        DesktopDirectLinkUpdateApplier(
            installationFolder = AppInfo.installationFolder,
            updateFolder = definedPaths.updateDir.toString(),
            logDir = definedPaths.logDir.toString(),
            appName = AppInfo.name,
            updatePreparer = UpdateDownloaderViaDownloadSystem(
                get(),
                get(),
            ),
        )
    }
    single<UpdateChecker> {
        GithubUpdateChecker(
            AppVersion.get(),
            githubApi = GithubApi(
                owner = SharedConstants.projectGithubOwner,
                repo = SharedConstants.projectGithubRepo,
                client = get(),
            )
        )
    }
    single {
        UpdateManager(
            updateChecker = get(),
            updateApplier = get(),
            appVersionTracker = get(),
        )
    }
}
val startUpModule = module {
    single {
        Startup.getStartUpManagerForDesktop(
            name = AppInfo.displayName,
            path = AppInfo.mainExeFile,
            args = listOf(AppArguments.Args.BACKGROUND),
            packageName = AppInfo.packageName,
        )
    }.apply {
        bind<AbstractStartupManager>()
    }
}
val nativeMessagingModule = module {
    single<NativeMessaging> {
        NativeMessaging.getDefault(get())
    }
}

val appModule = module {
    includes(downloaderModule)
    includes(downloadSystemModule)
    includes(coroutineModule)
    includes(jsonModule)
    includes(integrationModule)
    includes(updaterModule)
    includes(startUpModule)
    includes(nativeMessagingModule)
//    single {
//        NetworkChecker(get())
//    }
    single {
        AppInfo.definedPaths
    }.bind<DefinedPaths>()
    single {
        AppRepository(
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
        )
    }.apply {
        bind<BaseAppRepository>()
        bind<SizeAndSpeedUnitProvider>()
    }
    single {
        ThemeManager(get(), get(), get())
    }
    single {
        FontManager(get())
    }
    single {
        LanguageManager(
            get(),
            LanguageSourceProvider(
                EmooDMLanguageResources.defaultLanguageResource,
                EmooDMLanguageResources.languages,
            )
        )
    }
    single {
        MyIcons
    }.apply {
        bind<IMyIcons>()
        bind<IIconResolver>()
    }
    single {
        val definedPaths = get<DefinedPaths>()
        ProxyDatastoreStorage(
            kotlinxSerializationDataStore(
                definedPaths.proxySettingsFile.toFile(),
                get(),
                ProxyData::default,
            )
        )
    }.bind<IProxyStorage>()
    single {
        val definedPaths = get<DefinedPaths>()
        AppSettingsStorage(
            createSchemaBasedDatastore(
                definedPaths.appSettingsFile.toFile(),
                get(),
                DesktopSettingsSchema,
            )
        )
    }.apply {
        bind<BaseAppSettingsStorage>()
        bind<LanguageStorage>()
        bind<ThemeSettingsStorage>()
        bind<INotificationSettingsStorage>()
    }
    single {
        val definedPaths = get<DesktopDefinedPaths>()
        PageStatesStorage(
            kotlinxSerializationDataStore(
                definedPaths.pageStatesStorageFile.toFile(),
                get(),
                PageStatesModel::default,
            )
        )
    }
    single {
        val lifecycle = LifecycleRegistry(
            Lifecycle.State.RESUMED
        )
        val context = DefaultComponentContext(lifecycle)
        runBlocking {
            withContext(Dispatchers.Main) {
                AppComponent(context)
            }
        }
    }.apply {
        bind<DesktopDownloadDialogManager>()
        bind<DesktopAddDownloadDialogManager>()
        bind<DesktopCategoryDialogManager>()
        bind<EditDownloadDialogManager>()
        bind<FileChecksumDialogManager>()
        bind<QueuePageManager>()
        bind<NotificationSender>()
        bind<DownloadItemOpener>()
        bind<PerHostSettingsPageManager>()
        bind<PowerActionManager>()
        bind<SettingsPageManager>()
    }
    single {
        RemovedDownloadsFromDiskTracker(
            get(), get(), get(),
        )
    }
    single {
        val definedPaths = get<DefinedPaths>()
        PreviousVersion(
            systemPath = definedPaths.systemDir.toFile(),
            currentVersion = AppInfo.version,
        )
    }
    single {
        AppVersionTracker(
            previousVersion = {
                // it MUST be booted first
                get<PreviousVersion>().get()
            },
            currentVersion = AppInfo.version,
        )
    }

    single {
        val appSettingsStorage: AppSettingsStorage = get()
        AppSSLFactoryProvider(
            ignoreSSLCertificates = appSettingsStorage.ignoreSSLCertificates
        )
    }
    single {
        val appSettingsStorage: AppSettingsStorage = get()
        AppHostNameVerifier(
            delegateHostnameVerifier = OkHostnameVerifier,
            ignoreHostNameVerification = appSettingsStorage.ignoreSSLCertificates
        )
    }
    single {
        val definedPaths = get<DefinedPaths>()
        DNSStorage(
            kotlinxSerializationDataStore(
                definedPaths.dnsSettingsFile.toFile(),
                get(),
                ::DnsSettings
            )
        )
    }.apply {
        bind<IDNSSettingsStorage>()
        bind<DnsOptionProvider>()
    }
    single<OkHttpClient>(BaseOKHttpClientQualifier) {
        val appSSLFactoryProvider: AppSSLFactoryProvider = get()
        val appHostNameVerifier: AppHostNameVerifier = get()
        OkHttpClient
            .Builder()
            .dispatcher(Dispatcher().apply {
                //bypass limit on concurrent connections!
                maxRequests = Int.MAX_VALUE
                maxRequestsPerHost = Int.MAX_VALUE
            })
            .sslSocketFactory(
                appSSLFactoryProvider.createSSLSocketFactory(),
                appSSLFactoryProvider.trustManager,
            )
            .hostnameVerifier(appHostNameVerifier)
            .build()
    }
    single<AppDns> {
        AppDns(get<OkHttpClient>(BaseOKHttpClientQualifier), get())
    }
    single<OkHttpClient> {
        val baseClient = get<OkHttpClient>(BaseOKHttpClientQualifier)
        val appDns: AppDns = get()
        baseClient.newBuilder()
            .protocols(listOf(Protocol.HTTP_1_1))
            .dns(appDns)
            .build()
    }
    single {
        KeepAwakeManager(
            platformKeepAwake(),
            get(),
            get(),
        )
    }
    single<SystemUsageMonitor> {
        platformSystemUsageMonitor()
    }
    single<IApplicationBackgroundTracker> {
        platformApplicationBackgroundTracker()
    }
    single<IPerHostSettingsStorage> {
        val definedPaths = get<DefinedPaths>()
        PerHostSettingsDatastoreStorage(
            kotlinxSerializationDataStore<List<PerHostSettingsItem>>(
                definedPaths.perHostSettingsFile.toFile(),
                get(),
                ::emptyList,
            )
        )
    }
    single {
        DownloadErrorMapperRegistryFactory().createRegistry()
    }
    single<IFailedDownloadErrorStorage> {
        FailedDownloadErrorStorageInMemory()
    }
    single {
        FailedDownloads(
            get(),
            get(),
            get(),
            get(),
        )
    }
    single<ISelectQueueStorage> {
        val definedPaths = get<DesktopDefinedPaths>()
        SelectQueueStorage(
            kotlinxSerializationDataStore<SelectQueueSettings>(
                definedPaths.selectQueueSettingsFile.toFile(),
                get(),
                ::SelectQueueSettings,
            )
        )
    }
    single {
        PerHostSettingsManager(get())
    }
    single { NotificationManager() }

    single {
        val definedPaths = get<DesktopDefinedPaths>()
        CustomRenderApi(definedPaths.renderApiFile)
    }
}


object Di : KoinComponent {
    fun boot() {
        startKoin {
            modules(appModule)
        }
    }
}
