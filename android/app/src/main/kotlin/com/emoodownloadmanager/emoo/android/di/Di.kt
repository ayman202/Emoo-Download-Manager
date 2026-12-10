package com.emoodownloadmanager.emoo.android.di

import AndroidDirectLinkUpdateApplier
import android.app.Application
import android.content.Context
import com.emoodownloadmanager.emoo.github.GithubApi
import com.emoodownloadmanager.emoo.UpdateDownloadLocationProvider
import com.emoodownloadmanager.emoo.UpdateManager
import com.emoodownloadmanager.emoo.android.EmooDMApp
import com.emoodownloadmanager.emoo.android.pages.home.HomePageStateToPersist
import com.emoodownloadmanager.emoo.android.pages.onboarding.permissions.EmooDMPermissions
import com.emoodownloadmanager.emoo.android.pages.onboarding.permissions.PermissionManager
import com.emoodownloadmanager.emoo.android.receiver.StartOnBootBroadcastReceiver
import com.emoodownloadmanager.emoo.android.repository.AppRepository
import com.emoodownloadmanager.emoo.android.storage.AndroidExtraDownloadItemSettings
import com.emoodownloadmanager.emoo.android.storage.AndroidExtraQueueSettings
import com.emoodownloadmanager.emoo.android.storage.AndroidOnBoardingStorage
import com.emoodownloadmanager.emoo.android.storage.AppSettingsStorage
import com.emoodownloadmanager.emoo.android.storage.BrowserBookmarksStorage
import com.emoodownloadmanager.emoo.android.storage.HomePageStorage
import com.emoodownloadmanager.emoo.android.storage.OnBoardingData
import com.emoodownloadmanager.emoo.android.util.EmooDMAppManager
import com.emoodownloadmanager.emoo.android.util.EmooDMServiceNotificationManager
import com.emoodownloadmanager.emoo.android.util.AndroidDefinedPaths
import com.emoodownloadmanager.emoo.android.util.AndroidDownloadItemOpener
import com.emoodownloadmanager.emoo.android.util.AppInfo
import com.emoodownloadmanager.emoo.shared.util.SharedConstants
import com.emoodownloadmanager.emoo.shared.ui.theme.ThemeManager
import com.emoodownloadmanager.emoo.downloader.queue.QueueManager
import com.emoodownloadmanager.emoo.shared.util.ui.icon.MyIcons
import com.emoodownloadmanager.emoo.shared.util.ui.theme.ISystemThemeDetector
import com.emoodownloadmanager.emoo.downloader.DownloadManagerMinimalControl
import com.emoodownloadmanager.emoo.downloader.DownloadSettings
import com.emoodownloadmanager.emoo.downloader.connection.HttpDownloaderClient
import com.emoodownloadmanager.emoo.downloader.connection.OkHttpHttpDownloaderClient
import com.emoodownloadmanager.emoo.downloader.db.*
import com.emoodownloadmanager.emoo.downloader.monitor.DownloadMonitor
import com.emoodownloadmanager.emoo.downloader.utils.IDiskStat
import com.emoodownloadmanager.emoo.resources.EmooDMLanguageResources
import com.emoodownloadmanager.emoo.shared.IApplicationBackgroundTracker
import com.emoodownloadmanager.emoo.shared.downloaderinui.DownloaderInUiRegistry
import com.emoodownloadmanager.emoo.shared.downloaderinui.hls.HLSDownloaderInUi
import com.emoodownloadmanager.emoo.shared.downloaderinui.http.HttpDownloaderInUi
import com.emoodownloadmanager.emoo.shared.platformApplicationBackgroundTracker
import com.emoodownloadmanager.emoo.shared.repository.BaseAppRepository
import com.emoodownloadmanager.emoo.shared.storage.appsettings.BaseAppSettingsStorage
import com.emoodownloadmanager.emoo.shared.storage.DnsSettings
import com.emoodownloadmanager.emoo.shared.storage.ExtraDownloadSettingsStorage
import com.emoodownloadmanager.emoo.shared.storage.ExtraQueueSettingsStorage
import com.emoodownloadmanager.emoo.shared.storage.IDNSSettingsStorage
import com.emoodownloadmanager.emoo.shared.storage.IExtraDownloadSettingsStorage
import com.emoodownloadmanager.emoo.shared.storage.IExtraQueueSettingsStorage
import com.emoodownloadmanager.emoo.shared.storage.ILastSavedLocationsStorage
import com.emoodownloadmanager.emoo.shared.storage.ISelectQueueStorage
import com.emoodownloadmanager.emoo.shared.storage.PerHostSettingsDatastoreStorage
import com.emoodownloadmanager.emoo.shared.storage.ProxyDatastoreStorage
import com.emoodownloadmanager.emoo.shared.storage.SelectQueueSettings
import com.emoodownloadmanager.emoo.shared.storage.appsettings.PlatformAppSettingsSchema
import com.emoodownloadmanager.emoo.shared.storage.impl.DNSStorage
import com.emoodownloadmanager.emoo.shared.storage.impl.LastSavedLocationStorage
import com.emoodownloadmanager.emoo.shared.storage.impl.SelectQueueStorage
import com.emoodownloadmanager.emoo.shared.ui.theme.ThemeSettingsStorage
import com.emoodownloadmanager.emoo.shared.ui.widget.NotificationManager
import com.emoodownloadmanager.emoo.shared.updater.UpdateDownloaderViaDownloadSystem
import com.emoodownloadmanager.emoo.shared.util.AndroidDiskStat
import com.emoodownloadmanager.emoo.shared.util.AndroidSystemThemeDetector
import com.emoodownloadmanager.emoo.shared.util.AppVersion
import com.emoodownloadmanager.emoo.shared.util.DefinedPaths
import com.emoodownloadmanager.emoo.shared.util.SizeAndSpeedUnitProvider
import com.emoodownloadmanager.emoo.shared.util.UserAgentProviderFromSettings
import com.emoodownloadmanager.emoo.shared.util.*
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
import com.emoodownloadmanager.emoo.shared.util.ondownloadcompletion.NoOpOnDownloadCompletionActionProvider
import com.emoodownloadmanager.emoo.shared.util.ondownloadcompletion.OnDownloadCompletionActionProvider
import com.emoodownloadmanager.emoo.shared.util.ondownloadcompletion.OnDownloadCompletionActionRunner
import com.emoodownloadmanager.emoo.shared.util.onqueuecompletion.NoopOnQueueCompletionActionProvider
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
import com.emoodownloadmanager.emoo.downloader.DownloaderRegistry
import com.emoodownloadmanager.emoo.downloader.connection.UserAgentProvider
import com.emoodownloadmanager.emoo.downloader.connection.proxy.AutoConfigurableProxyProvider
import com.emoodownloadmanager.emoo.downloader.connection.proxy.NoopSystemProxySelectorProvider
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
import com.emoodownloadmanager.emoo.android.util.AndroidNetworkMonitor
import com.emoodownloadmanager.emoo.android.util.WifiOnlyDownloadGuard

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
        AndroidDiskStat()
    }
    single<ISystemThemeDetector> {
        AndroidSystemThemeDetector(get())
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
    single<SystemProxySelectorProvider> {
        NoopSystemProxySelectorProvider()
    }
    single<AutoConfigurableProxyProvider> {
        AutoConfigurableProxyProvider.NoOp()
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
        DownloaderInUiRegistry().apply {
            add(get<HttpDownloaderInUi>())
            add(get<HLSDownloaderInUi>())
        }
    }.bind<DownloadItemStateFactory<IDownloadItem, DownloadJob>>()
    single {
        DownloaderRegistry().apply {
            add(get<HttpDownloader>())
            add(get<HLSDownloader>())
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
                get<BaseAppSettingsStorage>().defaultDownloadFolder.value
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
            AndroidExtraDownloadItemSettings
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
            AndroidExtraQueueSettings
        )
    }.apply {
        bind<IExtraQueueSettingsStorage<*>>()
    }
    single<OnDownloadCompletionActionProvider> {
        NoOpOnDownloadCompletionActionProvider()
    }
    single<OnQueueCompletionActionProvider> {
        NoopOnQueueCompletionActionProvider()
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
    single {
        PermissionManager(
            EmooDMPermissions.importantPermissions,
            get(),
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
            }
        }
    }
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
        AndroidDirectLinkUpdateApplier(
            updateDownloader = UpdateDownloaderViaDownloadSystem(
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
                client = OkHttpClient
                    .Builder()
                    .build()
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
        Startup.getStartUpManager(get(), StartOnBootBroadcastReceiver::class.java)
    }.apply {
        bind<AbstractStartupManager>()
    }
}

fun getAppModule(context: EmooDMApp) = module {
    includes(downloaderModule)
    includes(downloadSystemModule)
    includes(coroutineModule)
    includes(jsonModule)
    includes(updaterModule)
    includes(startUpModule)
//    single {
//        NetworkChecker(get())
//    }
    single {
        AppInfo.definedPaths
    }.apply {
        bind<DefinedPaths>()
        bind<AndroidDefinedPaths>()
    }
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
        )
    }.apply {
        bind<BaseAppRepository>()
        bind<SizeAndSpeedUnitProvider>()
    }
    single {
        ThemeManager(get(), get(), get())
    }
//    single {
//        FontManager(get())
//    }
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
                PlatformAppSettingsSchema,
            )
        )
    }.apply {
        bind<BaseAppSettingsStorage>()
        bind<LanguageStorage>()
        bind<ThemeSettingsStorage>()
        bind<INotificationSettingsStorage>()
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
            currentVersion = AppVersion.get(),
        )
    }
    single {
        AppVersionTracker(
            previousVersion = {
                // it MUST be booted first
                get<PreviousVersion>().get()
            },
            currentVersion = AppVersion.get(),
        )
    }

    single {
        val appSettingsStorage: BaseAppSettingsStorage = get()
        AppSSLFactoryProvider(
            ignoreSSLCertificates = appSettingsStorage.ignoreSSLCertificates
        )
    }
    single {
        val appSettingsStorage: BaseAppSettingsStorage = get()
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
    single<ILastSavedLocationsStorage> {
        val definedPaths = get<AndroidDefinedPaths>()
        LastSavedLocationStorage(
            kotlinxSerializationDataStore<List<String>>(
                definedPaths.lastSavedLocationFile.toFile(),
                get(),
                ::emptyList,
            )
        )
    }
    single<ISelectQueueStorage> {
        val definedPaths = get<AndroidDefinedPaths>()
        SelectQueueStorage(
            kotlinxSerializationDataStore<SelectQueueSettings>(
                definedPaths.selectQueueSettingsFile.toFile(),
                get(),
                ::SelectQueueSettings,
            )
        )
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
        PerHostSettingsManager(get())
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
    single { context }.apply {
        bind<EmooDMApp>()
        bind<Application>()
        bind<Context>()
    }
    single {
        EmooDMAppManager(get(), get(), get(), get(), get(), get(), get(), get())
    }
    single {
        AndroidNetworkMonitor(get())
    }
    single {
        WifiOnlyDownloadGuard(get(), get(), get(), get())
    }
    single {
        EmooDMServiceNotificationManager(get(), get(), get(), get(), get(), get())
    }
    single {
        AndroidDownloadItemOpener(get())
    }.apply {
        bind<DownloadItemOpener>()
    }
    single { NotificationManager() }
    single {
        val paths = get<AndroidDefinedPaths>()
        AndroidOnBoardingStorage(
            kotlinxSerializationDataStore(
                paths.onboardingFile.toFile(),
                get(),
                ::OnBoardingData,
            )
        )
    }
    single {
        val paths = get<AndroidDefinedPaths>()
        HomePageStorage(
            kotlinxSerializationDataStore(
                paths.homePageFile.toFile(),
                get(),
                ::HomePageStateToPersist,
            )
        )
    }
    single {
        val paths = get<AndroidDefinedPaths>()
        BrowserBookmarksStorage(
            kotlinxSerializationDataStore(
                paths.browserBookmarksFile.toFile(),
                get(),
                ::emptyList,
            )
        )
    }
}


object Di : KoinComponent {
    fun boot(applicationContext: EmooDMApp) {
        startKoin {
            modules(getAppModule(applicationContext))
        }
    }
}
