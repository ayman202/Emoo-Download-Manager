package com.emoodownloadmanager.emoo.desktop.ytdlp

import arrow.core.None
import arrow.core.Option
import arrow.core.getOrElse
import com.emoodownloadmanager.emoo.downloader.DownloadManager
import com.emoodownloadmanager.emoo.downloader.Downloader
import com.emoodownloadmanager.emoo.downloader.connection.IResponseInfo
import com.emoodownloadmanager.emoo.downloader.destination.DestWriter
import com.emoodownloadmanager.emoo.downloader.destination.DownloadDestination
import com.emoodownloadmanager.emoo.downloader.downloaditem.DownloadJob
import com.emoodownloadmanager.emoo.downloader.downloaditem.DownloadJobExtraConfig
import com.emoodownloadmanager.emoo.downloader.downloaditem.DownloadJobStatus
import com.emoodownloadmanager.emoo.downloader.downloaditem.DownloadStatus
import com.emoodownloadmanager.emoo.downloader.downloaditem.IDownloadCredentials
import com.emoodownloadmanager.emoo.downloader.downloaditem.IDownloadItem
import com.emoodownloadmanager.emoo.downloader.monitor.ProcessingDownloadItemFactoryInputs
import com.emoodownloadmanager.emoo.downloader.monitor.ProcessingDownloadItemState
import com.emoodownloadmanager.emoo.downloader.monitor.RangeBasedProcessingDownloadItemState
import com.emoodownloadmanager.emoo.downloader.monitor.UiRangedPart
import com.emoodownloadmanager.emoo.downloader.part.DownloadPart
import com.emoodownloadmanager.emoo.downloader.part.PartDownloadStatus
import com.emoodownloadmanager.emoo.integration.model.BrowserCookie
import com.emoodownloadmanager.emoo.shared.downloaderinui.BasicDownloadItem
import com.emoodownloadmanager.emoo.shared.downloaderinui.CredentialAndItemMapper
import com.emoodownloadmanager.emoo.shared.downloaderinui.DownloadSize
import com.emoodownloadmanager.emoo.shared.downloaderinui.DownloaderInUi
import com.emoodownloadmanager.emoo.shared.downloaderinui.LinkChecker
import com.emoodownloadmanager.emoo.shared.downloaderinui.add.NewDownloadInputs
import com.emoodownloadmanager.emoo.shared.downloaderinui.add.NewDownloadUiChecker
import com.emoodownloadmanager.emoo.shared.downloaderinui.edit.DownloadConflictDetector
import com.emoodownloadmanager.emoo.shared.downloaderinui.edit.EditDownloadChecker
import com.emoodownloadmanager.emoo.shared.downloaderinui.edit.EditDownloadInputs
import com.emoodownloadmanager.emoo.shared.ui.configurable.Configurable
import com.emoodownloadmanager.emoo.shared.util.DownloadSystem
import com.emoodownloadmanager.emoo.shared.util.perhostsettings.PerHostSettingsItem
import com.emoodownloadmanager.emoo.util.HttpUrlUtils
import com.emoodownloadmanager.emoo.util.compose.StringSource
import com.emoodownloadmanager.emoo.util.compose.asStringSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import java.io.File
import java.io.IOException
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.UUID
import kotlin.reflect.KClass

@Serializable
data class YtDlpDownloadCredentials(
    override val link: String,
    override val downloadPage: String? = null,
    val formatIds: List<String> = emptyList(),
    val container: String = "mp4",
    val cookies: List<BrowserCookie> = emptyList(),
    val referer: String? = null,
    val userAgent: String? = null,
) : IDownloadCredentials {
    override fun validateCredentials() {
        HttpUrlUtils.isValidUrl(link)
    }

    override fun copy(
        link: Option<String>,
        downloadPage: Option<String?>,
    ): IDownloadCredentials {
        return copy(
            link = link.getOrElse { this.link },
            downloadPage = downloadPage.getOrElse { this.downloadPage },
        )
    }
}

@Serializable
data class YtDlpDownloadItem(
    override var id: Long,
    override var folder: String,
    override var name: String,
    override var link: String,
    override var contentLength: Long = IDownloadItem.LENGTH_UNKNOWN,
    override var downloadPage: String? = null,
    override var dateAdded: Long,
    override var startTime: Long? = null,
    override var completeTime: Long? = null,
    override var status: DownloadStatus = DownloadStatus.Added,
    override var preferredConnectionCount: Int? = null,
    override var speedLimit: Long = 0,
    override var fileChecksum: String? = null,
    var formatIds: List<String> = emptyList(),
    var container: String = "mp4",
    var cookies: List<BrowserCookie> = emptyList(),
    var referer: String? = null,
    var userAgent: String? = null,
) : IDownloadItem {
    override fun copy(
        id: Option<Long>,
        folder: Option<String>,
        name: Option<String>,
        link: Option<String>,
        contentLength: Option<Long>,
        downloadPage: Option<String?>,
        dateAdded: Option<Long>,
        startTime: Option<Long?>,
        completeTime: Option<Long?>,
        status: Option<DownloadStatus>,
        preferredConnectionCount: Option<Int?>,
        speedLimit: Option<Long>,
        fileChecksum: Option<String?>,
    ): IDownloadItem {
        return copy(
            id = id.getOrElse { this.id },
            folder = folder.getOrElse { this.folder },
            name = name.getOrElse { this.name },
            link = link.getOrElse { this.link },
            contentLength = contentLength.getOrElse { this.contentLength },
            downloadPage = downloadPage.getOrElse { this.downloadPage },
            dateAdded = dateAdded.getOrElse { this.dateAdded },
            startTime = startTime.getOrElse { this.startTime },
            completeTime = completeTime.getOrElse { this.completeTime },
            status = status.getOrElse { this.status },
            preferredConnectionCount = preferredConnectionCount.getOrElse { this.preferredConnectionCount },
            speedLimit = speedLimit.getOrElse { this.speedLimit },
            fileChecksum = fileChecksum.getOrElse { this.fileChecksum },
        )
    }

    override fun copy(
        link: Option<String>,
        downloadPage: Option<String?>,
    ): YtDlpDownloadItem {
        return copy(
            link = link.getOrElse { this.link },
            downloadPage = downloadPage.getOrElse { this.downloadPage },
        )
    }

    fun snapshot(): YtDlpDownloadItem = YtDlpDownloadItem(
        id = id,
        folder = folder,
        name = name,
        link = link,
        contentLength = contentLength,
        downloadPage = downloadPage,
        dateAdded = dateAdded,
        startTime = startTime,
        completeTime = completeTime,
        status = status,
        preferredConnectionCount = preferredConnectionCount,
        speedLimit = speedLimit,
        fileChecksum = fileChecksum,
        formatIds = formatIds,
        container = container,
        cookies = cookies,
        referer = referer,
        userAgent = userAgent,
    )

    override fun validateCredentials() {
        HttpUrlUtils.isValidUrl(link)
    }

    override fun validateItem() {
        validateCredentials()
    }

    override fun withCredentials(credentials: IDownloadCredentials): IDownloadItem {
        return if (credentials is YtDlpDownloadCredentials) {
            copy(
                link = credentials.link,
                downloadPage = credentials.downloadPage,
                formatIds = credentials.formatIds,
                container = credentials.container,
                cookies = credentials.cookies,
                referer = credentials.referer,
                userAgent = credentials.userAgent,
            )
        } else {
            this
        }
    }

    fun applyFrom(other: YtDlpDownloadItem) {
        id = other.id
        folder = other.folder
        name = other.name
        link = other.link
        contentLength = other.contentLength
        downloadPage = other.downloadPage
        dateAdded = other.dateAdded
        startTime = other.startTime
        completeTime = other.completeTime
        status = other.status
        preferredConnectionCount = other.preferredConnectionCount
        speedLimit = other.speedLimit
        fileChecksum = other.fileChecksum
        formatIds = other.formatIds
        container = other.container
        cookies = other.cookies
        referer = other.referer
        userAgent = other.userAgent
    }

    fun toCredentials(): YtDlpDownloadCredentials = YtDlpDownloadCredentials(
        link = link,
        downloadPage = downloadPage,
        formatIds = formatIds,
        container = container,
        cookies = cookies,
        referer = referer,
        userAgent = userAgent,
    )
}

class YtDlpDownloadDestination(
    private val item: YtDlpDownloadItem,
    private val tempDir: File,
) : DownloadDestination(File(item.folder, item.name)) {

    @Volatile
    private var pendingProducedFile: File? = null

    fun setProducedFile(file: File) {
        pendingProducedFile = file
    }

    override fun getWriterFor(part: DownloadPart): DestWriter {
        throw UnsupportedOperationException("yt-dlp manages its own output files")
    }

    override fun canGetFileWriter(): Boolean = false

    override suspend fun prepareFile(onProgressUpdate: (Int?) -> Unit) {
        tempDir.mkdirs()
    }

    override suspend fun isDownloadedPartsIsValid(): Boolean = true

    override fun flush() {}

    override fun onAllPartsCompleted(onProgressUpdate: (Int?) -> Unit) {
        val src = pendingProducedFile ?: error("No downloaded file produced by yt-dlp")
        val target = File(item.folder, item.name).canonicalFile.absoluteFile
        prepareDestinationFolder(target)
        moveFileReplacing(src, target)
        pendingProducedFile = null
        super.onAllPartsCompleted(onProgressUpdate)
    }

    override fun cleanUpJunkFiles() {
        tempDir.deleteRecursively()
    }

    override fun deleteOutputFile() {
        File(item.folder, item.name).delete()
    }

    override fun moveOutput(to: File) {
        val current = File(item.folder, item.name)
        if (current.exists() && current.canonicalFile != to.canonicalFile) {
            prepareDestinationFolder(to)
            moveFileReplacing(current, to)
        }
    }

    private fun moveFileReplacing(src: File, target: File) {
        if (src.canonicalFile == target.canonicalFile) return
        try {
            Files.move(
                src.toPath(),
                target.toPath(),
                StandardCopyOption.REPLACE_EXISTING,
                StandardCopyOption.ATOMIC_MOVE,
            )
        } catch (_: AtomicMoveNotSupportedException) {
            try {
                Files.move(
                    src.toPath(),
                    target.toPath(),
                    StandardCopyOption.REPLACE_EXISTING,
                )
            } catch (_: IOException) {
                src.copyTo(target, overwrite = true)
                src.delete()
            }
        } catch (_: IOException) {
            src.copyTo(target, overwrite = true)
            src.delete()
        }
    }
}

class YtDlpDownloadJob(
    override val downloadItem: YtDlpDownloadItem,
    downloadManager: DownloadManager,
    private val streamRunner: YtDlpDownloadRunner,
) : DownloadJob(downloadManager) {

    private val tempDir = File(downloadManager.downloadDataFolder, "ytdlp-${downloadItem.id}")
    private val destination = YtDlpDownloadDestination(downloadItem, tempDir)
    private val saveLock = Mutex()
    private val progressLock = Any()

    private var lastSavedItem: YtDlpDownloadItem? = null

    @Volatile
    private var completedTracksBytes = 0L

    @Volatile
    private var currentTrackMaxBytes = 0L

    @Volatile
    private var lastReportedTrackTotal = 0L

    @Volatile
    private var liveDownloadedBytes = 0L

    @Volatile
    var lastPercent: Int = 0
        private set

    override fun getDestination(): DownloadDestination = destination

    override suspend fun actualBoot() {
        if (downloadItem.status == DownloadStatus.Completed) {
            val target = File(downloadItem.folder, downloadItem.name)
            if (target.isFile) {
                liveDownloadedBytes = target.length()
                lastPercent = 100
            }
        }
    }

    override fun initializeDestination() {
        tempDir.mkdirs()
    }

    override suspend fun reset() {
        pause()
        tempDir.deleteRecursively()
        synchronized(progressLock) {
            completedTracksBytes = 0L
            currentTrackMaxBytes = 0L
            lastReportedTrackTotal = 0L
            liveDownloadedBytes = 0L
            lastPercent = 0
        }
        downloadItem.status = DownloadStatus.Added
        downloadItem.startTime = null
        downloadItem.completeTime = null
        saveState()
        downloadManager.onDownloadItemChange(downloadItem)
    }

    override suspend fun resume() {
        if (isDownloadActive.value) return
        boot()
        val newScope = newScopeBasedOn(scope)
        activeDownloadScope = newScope
        _isDownloadActive.update { true }

        newScope.launch(Dispatchers.IO) {
            try {
                onDownloadResuming(isFirstAttempt = true)
                if (downloadItem.startTime == null) {
                    downloadItem.startTime = System.currentTimeMillis()
                }
                downloadItem.status = DownloadStatus.Downloading
                saveState()
                onDownloadResumed()
                startAutoSaver()

                tempDir.mkdirs()
                val cookieFile = writeTempCookieFile(downloadItem.cookies)
                val produced = try {
                    streamRunner.download(
                        pageUrl = downloadItem.downloadPage ?: downloadItem.link,
                        formatIds = downloadItem.formatIds,
                        container = downloadItem.container,
                        outputDir = tempDir,
                        baseName = "video",
                        cookiesFile = cookieFile,
                        requestHeaders = VideoRequestHeaders(
                            referer = downloadItem.referer,
                            userAgent = downloadItem.userAgent,
                        ),
                        onProgress = ::handleProgress,
                    )
                } finally {
                    cookieFile?.delete()
                }

                ensureUniqueNameForExtension(produced.extension)
                destination.setProducedFile(produced)
                if (activeDownloadScope === newScope) {
                    activeDownloadScope = null
                    onDownloadFinished()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (activeDownloadScope === newScope) {
                    activeDownloadScope = null
                    onDownloadCanceled(e)
                }
            }
        }
    }

    private fun handleProgress(progress: YtDlpProgress) {
        synchronized(progressLock) {
            val dl = progress.downloadedBytes
            val total = progress.totalBytes
            if (dl != null) {
                // When yt-dlp finishes the video track and starts audio, downloadedBytes resets near 0.
                if (
                    currentTrackMaxBytes > 0L &&
                    dl + 512L * 1024L < currentTrackMaxBytes &&
                    dl < currentTrackMaxBytes / 2L
                ) {
                    completedTracksBytes += maxOf(currentTrackMaxBytes, lastReportedTrackTotal)
                    currentTrackMaxBytes = 0L
                    lastReportedTrackTotal = 0L
                }
                currentTrackMaxBytes = maxOf(currentTrackMaxBytes, dl)
            }
            if (total != null && total > 0L) {
                lastReportedTrackTotal = maxOf(lastReportedTrackTotal, total)
            }
            val combinedDownloaded = completedTracksBytes + currentTrackMaxBytes
            if (combinedDownloaded > liveDownloadedBytes) {
                liveDownloadedBytes = combinedDownloaded
            }
            val combinedTotal = completedTracksBytes + lastReportedTrackTotal
            if (combinedTotal > downloadItem.contentLength) {
                downloadItem.contentLength = combinedTotal
            } else if (downloadItem.contentLength > 0L && liveDownloadedBytes > downloadItem.contentLength) {
                downloadItem.contentLength = liveDownloadedBytes
            }
            lastPercent = if (downloadItem.contentLength > 0L) {
                ((liveDownloadedBytes * 100L) / downloadItem.contentLength).toInt().coerceIn(0, 99)
            } else {
                maxOf(lastPercent, progress.percent.coerceIn(0, 99))
            }
        }
    }

    private fun writeTempCookieFile(cookies: List<BrowserCookie>): File? {
        if (cookies.isEmpty()) return null
        val file = File(tempDir, "cookies-${UUID.randomUUID()}.txt")
        CookieSupport.writeNetscapeFile(cookies, file)
        return file
    }

    private fun ensureUniqueNameForExtension(extension: String) {
        if (extension.isBlank()) return
        val currentFile = File(downloadItem.name)
        if (extension.equals(currentFile.extension, ignoreCase = true)) return
        val folder = File(downloadItem.folder)
        val base = currentFile.nameWithoutExtension.ifBlank { "video" }
        var candidate = File(folder, "$base.$extension")
        var counter = 1
        while (candidate.exists()) {
            candidate = File(folder, "$base ($counter).$extension")
            counter++
        }
        downloadItem.name = candidate.name
        downloadManager.onDownloadItemChange(downloadItem)
    }

    override suspend fun pause(throwable: Throwable) {
        boot()
        val jobToCancel = activeDownloadScope?.coroutineContext?.job
        activeDownloadScope = null
        jobToCancel?.cancelAndJoin()
        if (downloadItem.status != DownloadStatus.Completed && status.value !is DownloadJobStatus.Finished) {
            onDownloadCanceled(throwable)
        }
    }

    override fun onDownloadFinishedBeforeSave() {
        val target = File(downloadItem.folder, downloadItem.name)
        if (target.isFile) {
            val size = target.length()
            downloadItem.contentLength = size
            liveDownloadedBytes = size
        }
        lastPercent = 100
        downloadItem.cookies = emptyList()
    }

    override suspend fun saveState() {
        saveLock.withLock {
            val copy = downloadItem.snapshot()
            if (lastSavedItem != copy) {
                downloadManager.dlListDb.update(copy)
                lastSavedItem = copy
            }
        }
    }

    override fun getDownloadedSize(): Long = liveDownloadedBytes

    override fun reloadSettings() {}

    override suspend fun changeConfig(
        updater: (IDownloadItem) -> Unit,
        extraConfig: DownloadJobExtraConfig?,
    ): IDownloadItem {
        boot()
        val previousItem = downloadItem.snapshot()
        val newItem = previousItem.snapshot().apply(updater)
        val previousDestination = downloadManager.calculateOutputFile(previousItem)
        val newDestination = downloadManager.calculateOutputFile(newItem)
        if (previousDestination != newDestination) {
            if (isDownloadActive.value) {
                pause()
            }
            destination.moveOutput(newDestination)
        }
        downloadItem.applyFrom(newItem)
        saveState()
        return downloadItem
    }

    override suspend fun extraConfigsReceived(config: DownloadJobExtraConfig) {}
}

class YtDlpDownloader(
    streamRunner: Lazy<YtDlpDownloadRunner>,
) : Downloader<YtDlpDownloadItem, YtDlpDownloadJob, YtDlpDownloadCredentials> {

    private val streamRunner by streamRunner

    override fun createJob(
        item: YtDlpDownloadItem,
        downloadManager: DownloadManager,
    ): YtDlpDownloadJob {
        return YtDlpDownloadJob(
            downloadItem = item,
            downloadManager = downloadManager,
            streamRunner = streamRunner,
        )
    }

    override fun accept(item: IDownloadItem): Boolean = item is YtDlpDownloadItem

    override val downloadItemClass: KClass<YtDlpDownloadItem> = YtDlpDownloadItem::class
    override val downloadCredentialsClass: KClass<YtDlpDownloadCredentials> = YtDlpDownloadCredentials::class
    override val downloadJobClass: KClass<YtDlpDownloadJob> = YtDlpDownloadJob::class
    override val downloadItemSerializer: KSerializer<YtDlpDownloadItem> = YtDlpDownloadItem.serializer()
    override val downloadCredentialsSerializer: KSerializer<YtDlpDownloadCredentials> =
        YtDlpDownloadCredentials.serializer()

    override fun convertToCredentials(item: YtDlpDownloadItem): YtDlpDownloadCredentials =
        item.toCredentials()
}

data class YtDlpResponseInfo(
    override val isSuccessFul: Boolean = true,
    override val requiresAuth: Boolean = false,
    override val requireBasicAuth: Boolean = false,
    override val resumeSupport: Boolean = true,
    override val isWebPage: Boolean = false,
    override val unsuccessFullException: Throwable? = null,
) : IResponseInfo

class YtDlpLinkChecker(
    initialCredentials: YtDlpDownloadCredentials,
) : LinkChecker<YtDlpDownloadCredentials, YtDlpResponseInfo, DownloadSize.Bytes>(initialCredentials) {
    override val suggestedName: StateFlow<String?> = MutableStateFlow(null)
    override val downloadSize: StateFlow<DownloadSize.Bytes?> = MutableStateFlow(null)
    override fun infoUpdated(responseInfo: YtDlpResponseInfo?) {}
    override suspend fun actualCheck(credentials: YtDlpDownloadCredentials): YtDlpResponseInfo =
        YtDlpResponseInfo()
}

class YtDlpItemToCredentialMapper :
    CredentialAndItemMapper<YtDlpDownloadCredentials, YtDlpDownloadItem> {
    override fun itemToCredentials(item: YtDlpDownloadItem): YtDlpDownloadCredentials =
        item.toCredentials()

    override fun appliedCredentialsToItem(
        item: YtDlpDownloadItem,
        credentials: YtDlpDownloadCredentials,
    ): YtDlpDownloadItem = item.withCredentials(credentials) as YtDlpDownloadItem

    override fun itemWithEditedName(item: YtDlpDownloadItem, name: String): YtDlpDownloadItem =
        item.copy(name = name)

    override fun credentialsWithEditedLink(
        credentials: YtDlpDownloadCredentials,
        link: String,
    ): YtDlpDownloadCredentials = credentials.copy(link = link)
}

class YtDlpNewDownloadUiChecker(
    initialCredentials: YtDlpDownloadCredentials,
    downloaderInUi: YtDlpDownloaderInUi,
    initialFolder: String,
    initialName: String,
    downloadSystem: DownloadSystem,
    scope: CoroutineScope,
) : NewDownloadUiChecker<YtDlpDownloadCredentials, YtDlpResponseInfo, DownloadSize.Bytes, YtDlpLinkChecker>(
    initialCredentials = initialCredentials,
    linkCheckerFactory = downloaderInUi,
    initialFolder = initialFolder,
    initialName = initialName,
    downloadSystem = downloadSystem,
    scope = scope,
)

class YtDlpNewDownloadInputs(
    initialCredentials: YtDlpDownloadCredentials,
    initialFolder: String,
    initialName: String,
    uiChecker: YtDlpNewDownloadUiChecker,
) : NewDownloadInputs<YtDlpDownloadItem, YtDlpDownloadCredentials, YtDlpResponseInfo, DownloadSize.Bytes, YtDlpLinkChecker>(
    uiChecker,
) {
    override val downloadItem: StateFlow<YtDlpDownloadItem> = MutableStateFlow(
        YtDlpDownloadItem(
            id = -1,
            folder = initialFolder,
            name = initialName,
            link = initialCredentials.link,
            downloadPage = initialCredentials.downloadPage,
            dateAdded = openedTime,
            formatIds = initialCredentials.formatIds,
            container = initialCredentials.container,
            cookies = initialCredentials.cookies,
            referer = initialCredentials.referer,
            userAgent = initialCredentials.userAgent,
        )
    )
    override val downloadJobConfig: StateFlow<DownloadJobExtraConfig?> = MutableStateFlow(null)
    override val configurableList: List<Configurable<*>> = emptyList()
    override fun applyHostSettingsToExtraConfig(extraConfig: PerHostSettingsItem) {}
    override fun downloadSizeToStringSource(downloadSize: DownloadSize.Bytes): StringSource? = null
}

class YtDlpEditDownloadChecker(
    currentDownloadItem: MutableStateFlow<YtDlpDownloadItem>,
    editedDownloadItem: MutableStateFlow<YtDlpDownloadItem>,
    linkChecker: YtDlpLinkChecker,
    conflictDetector: DownloadConflictDetector,
    scope: CoroutineScope,
) : EditDownloadChecker<YtDlpDownloadItem, YtDlpDownloadCredentials, YtDlpResponseInfo, DownloadSize.Bytes, YtDlpLinkChecker>(
    currentDownloadItem = currentDownloadItem,
    editedDownloadItem = editedDownloadItem,
    linkChecker = linkChecker,
    conflictDetector = conflictDetector,
    scope = scope,
) {
    override fun check() {}
}

class YtDlpEditDownloadInputs(
    currentDownloadItem: MutableStateFlow<YtDlpDownloadItem>,
    editedDownloadItem: MutableStateFlow<YtDlpDownloadItem>,
    conflictDetector: DownloadConflictDetector,
    scope: CoroutineScope,
    downloaderInUi: YtDlpDownloaderInUi,
) : EditDownloadInputs<YtDlpDownloadItem, YtDlpDownloadCredentials, YtDlpResponseInfo, DownloadSize.Bytes, YtDlpLinkChecker, YtDlpItemToCredentialMapper>(
    currentDownloadItem = currentDownloadItem,
    editedDownloadItem = editedDownloadItem,
    mapper = YtDlpItemToCredentialMapper(),
    scope = scope,
    conflictDetector = conflictDetector,
    linkCheckerFactory = downloaderInUi,
    editDownloadCheckerFactory = downloaderInUi,
) {
    override val downloadJobConfig: StateFlow<DownloadJobExtraConfig?> = MutableStateFlow(null)
    override val configurableList: List<Configurable<*>> = emptyList()
    override fun applyEditedItemTo(item: YtDlpDownloadItem) {}
    override fun downloadSizeToStringSource(downloadSize: DownloadSize.Bytes): StringSource =
        "${downloadSize.bytes} B".asStringSource()
}

class YtDlpDownloaderInUi(
    downloader: YtDlpDownloader,
) : DownloaderInUi<
        YtDlpDownloadCredentials,
        YtDlpResponseInfo,
        DownloadSize.Bytes,
        YtDlpLinkChecker,
        YtDlpDownloadItem,
        YtDlpNewDownloadInputs,
        YtDlpEditDownloadInputs,
        YtDlpItemToCredentialMapper,
        YtDlpDownloadJob,
        YtDlpDownloader,
        >(downloader) {

    override val name: StringSource = "yt-dlp".asStringSource()

    override fun acceptDownloadCredentials(item: IDownloadCredentials): Boolean =
        item is YtDlpDownloadCredentials

    override fun supportsThisLink(link: String): Boolean = false

    override fun createMinimumCredentials(link: String): YtDlpDownloadCredentials =
        YtDlpDownloadCredentials(link = link)

    override fun createBareDownloadItem(
        credentials: YtDlpDownloadCredentials,
        basicDownloadItem: BasicDownloadItem,
    ): YtDlpDownloadItem {
        return YtDlpDownloadItem(
            id = -1,
            folder = basicDownloadItem.folder,
            name = basicDownloadItem.name,
            link = credentials.link,
            contentLength = basicDownloadItem.contentLength,
            downloadPage = credentials.downloadPage,
            dateAdded = System.currentTimeMillis(),
            preferredConnectionCount = basicDownloadItem.preferredConnectionCount,
            speedLimit = basicDownloadItem.speedLimit,
            fileChecksum = basicDownloadItem.fileChecksum,
            formatIds = credentials.formatIds,
            container = credentials.container,
            cookies = credentials.cookies,
            referer = credentials.referer,
            userAgent = credentials.userAgent,
        )
    }

    override fun createProcessingDownloadItemState(
        props: ProcessingDownloadItemFactoryInputs<YtDlpDownloadJob>,
    ): ProcessingDownloadItemState {
        val job = props.downloadJob
        val item = job.downloadItem
        val downloaded = job.getDownloadedSize()
        val contentLength = item.contentLength
        val status = job.status.value
        val partStatus = when (status) {
            is DownloadJobStatus.Downloading,
            is DownloadJobStatus.PreparingFile,
                -> PartDownloadStatus.ReceivingData

            is DownloadJobStatus.Resuming,
            is DownloadJobStatus.Retrying,
                -> PartDownloadStatus.Connecting

            is DownloadJobStatus.Canceled -> PartDownloadStatus.Canceled(status.e)
            DownloadJobStatus.Finished -> PartDownloadStatus.Completed
            DownloadJobStatus.IDLE -> PartDownloadStatus.IDLE
        }
        val partPercent = if (contentLength > 0L) {
            ((downloaded * 100L) / contentLength).toInt().coerceIn(0, 100)
        } else {
            job.lastPercent.takeIf { it > 0 }
        }
        val part = UiRangedPart(
            id = 0L,
            status = partStatus,
            howMuchProceed = downloaded,
            percent = partPercent,
            length = contentLength.takeIf { it > 0L },
            partSpace = 1f,
        )
        return RangeBasedProcessingDownloadItemState(
            id = item.id,
            folder = item.folder,
            name = item.name,
            downloadLink = item.link,
            contentLength = contentLength,
            saveLocation = File(item.folder, item.name).absolutePath,
            dateAdded = item.dateAdded,
            startTime = item.startTime ?: 0L,
            completeTime = item.completeTime ?: 0L,
            status = status,
            speed = props.speed,
            parts = listOf(part),
            supportResume = true,
            isWaiting = props.isWaiting,
        )
    }

    override fun createLinkChecker(initialCredentials: YtDlpDownloadCredentials): YtDlpLinkChecker =
        YtDlpLinkChecker(initialCredentials)

    override fun newDownloadUiChecker(
        initialCredentials: YtDlpDownloadCredentials,
        initialFolder: String,
        initialName: String,
        downloadSystem: DownloadSystem,
        scope: CoroutineScope,
    ): NewDownloadUiChecker<YtDlpDownloadCredentials, YtDlpResponseInfo, DownloadSize.Bytes, YtDlpLinkChecker> {
        return YtDlpNewDownloadUiChecker(
            initialCredentials = initialCredentials,
            downloaderInUi = this,
            initialFolder = initialFolder,
            initialName = initialName,
            downloadSystem = downloadSystem,
            scope = scope,
        )
    }

    override fun createEditDownloadChecker(
        currentDownloadItem: MutableStateFlow<YtDlpDownloadItem>,
        editedDownloadItem: MutableStateFlow<YtDlpDownloadItem>,
        linkChecker: YtDlpLinkChecker,
        conflictDetector: DownloadConflictDetector,
        scope: CoroutineScope,
    ): EditDownloadChecker<YtDlpDownloadItem, YtDlpDownloadCredentials, YtDlpResponseInfo, DownloadSize.Bytes, YtDlpLinkChecker> {
        return YtDlpEditDownloadChecker(
            currentDownloadItem = currentDownloadItem,
            editedDownloadItem = editedDownloadItem,
            linkChecker = linkChecker,
            conflictDetector = conflictDetector,
            scope = scope,
        )
    }

    override fun createNewDownloadInputs(
        initialCredentials: YtDlpDownloadCredentials,
        initialFolder: String,
        initialName: String,
        downloadSystem: DownloadSystem,
        scope: CoroutineScope,
    ): YtDlpNewDownloadInputs {
        val checker = YtDlpNewDownloadUiChecker(
            initialCredentials = initialCredentials,
            downloaderInUi = this,
            initialFolder = initialFolder,
            initialName = initialName,
            downloadSystem = downloadSystem,
            scope = scope,
        )
        return YtDlpNewDownloadInputs(
            initialCredentials = initialCredentials,
            initialFolder = initialFolder,
            initialName = initialName,
            uiChecker = checker,
        )
    }

    override fun createEditDownloadInputs(
        currentDownloadItem: MutableStateFlow<YtDlpDownloadItem>,
        editedDownloadItem: MutableStateFlow<YtDlpDownloadItem>,
        conflictDetector: DownloadConflictDetector,
        scope: CoroutineScope,
    ): YtDlpEditDownloadInputs {
        return YtDlpEditDownloadInputs(
            currentDownloadItem = currentDownloadItem,
            editedDownloadItem = editedDownloadItem,
            conflictDetector = conflictDetector,
            scope = scope,
            downloaderInUi = this,
        )
    }
}