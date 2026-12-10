package com.emoodownloadmanager.emoo.android.pages.home

import com.emoodownloadmanager.emoo.resources.Res
import com.emoodownloadmanager.emoo.shared.pagemanager.DownloadDialogManager
import com.emoodownloadmanager.emoo.shared.pagemanager.EditDownloadDialogManager
import com.emoodownloadmanager.emoo.shared.pagemanager.FileChecksumDialogManager
import com.emoodownloadmanager.emoo.shared.pages.home.AbstractDownloadActions
import com.emoodownloadmanager.emoo.shared.util.DownloadSystem
import com.emoodownloadmanager.emoo.shared.util.category.CategoryManager
import com.emoodownloadmanager.emoo.shared.util.ui.icon.MyIcons
import com.emoodownloadmanager.emoo.downloader.downloaditem.DownloadJobStatus
import com.emoodownloadmanager.emoo.downloader.monitor.CompletedDownloadItemState
import com.emoodownloadmanager.emoo.downloader.monitor.IDownloadItemState
import com.emoodownloadmanager.emoo.downloader.monitor.statusOrFinished
import com.emoodownloadmanager.emoo.downloader.queue.QueueManager
import com.emoodownloadmanager.emoo.util.compose.action.buildMenu
import com.emoodownloadmanager.emoo.util.compose.action.simpleAction
import com.emoodownloadmanager.emoo.util.compose.asStringSource
import com.emoodownloadmanager.emoo.util.flow.mapStateFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class AndroidDownloadActions(
    scope: CoroutineScope,
    downloadSystem: DownloadSystem,
    downloadDialogManager: DownloadDialogManager,
    editDownloadDialogManager: EditDownloadDialogManager,
    fileChecksumDialogManager: FileChecksumDialogManager,
    selections: StateFlow<List<IDownloadItemState>>,
    mainItem: StateFlow<Long?>,
    queueManager: QueueManager,
    categoryManager: CategoryManager,
    openFile: (Long) -> Unit,
    openWith: (Long) -> Unit,
    requestDelete: (List<Long>) -> Unit,
    onRequestShareFiles: (ids: List<CompletedDownloadItemState>) -> Unit,
    requestShowQR: (List<Long>) -> Unit,
) : AbstractDownloadActions(
    scope = scope,
    downloadSystem = downloadSystem,
    downloadDialogManager = downloadDialogManager,
    editDownloadDialogManager = editDownloadDialogManager,
    fileChecksumDialogManager = fileChecksumDialogManager,
    selections = selections,
    mainItem = mainItem,
    queueManager = queueManager,
    categoryManager = categoryManager,
    openFile = openFile,
    openWith = openWith,
    requestDelete = requestDelete,
    requestShowQR = requestShowQR,
) {
    val shareAction = simpleAction(
        title = Res.string.share.asStringSource(),
        icon = MyIcons.share,
        checkEnable = selections.mapStateFlow { list ->
            list.any { it.statusOrFinished() is DownloadJobStatus.Finished }
        },
        onActionPerformed = {
            scope.launch {
                onRequestShareFiles(selections.value.filterIsInstance<CompletedDownloadItemState>())
            }
        }
    )
    private val mainOptions = buildMenu {
        +resumeAction
        +pauseAction
        +deleteAction
        +openDownloadDialogAction
    }
    private val extraMenu = buildMenu {
        +openFileAction
        +openWithAction
        +shareAction
        separator()
        +reDownloadAction
        separator()
        +moveToQueueItems
        +moveToCategoryAction
        separator()
        subMenu(Res.string.copy.asStringSource(), MyIcons.copy) {
            +copyDownloadLinkAction
            +copyDownloadCredentialsAsJsonAction
            +copyDownloadCredentialsAsCurlAction
            +copyDownloadCredentialsAsQRAction
        }
        +editDownloadAction
        +fileChecksumAction
    }
    val androidMenu = buildMenu {
        mainOptions.forEach {
            +it
        }
        subMenu(
            title = Res.string.more_options.asStringSource(),
            icon = MyIcons.menu,
        ) {
            extraMenu.forEach { +it }
        }
    }
}
