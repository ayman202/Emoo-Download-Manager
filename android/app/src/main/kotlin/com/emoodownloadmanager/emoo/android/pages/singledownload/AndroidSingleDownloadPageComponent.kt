package com.emoodownloadmanager.emoo.android.pages.singledownload

import com.emoodownloadmanager.emoo.android.storage.AndroidExtraDownloadItemSettings
import com.emoodownloadmanager.emoo.resources.Res
import com.emoodownloadmanager.emoo.shared.pagemanager.DownloadErrorDialogManager
import com.emoodownloadmanager.emoo.shared.repository.BaseAppRepository
import com.emoodownloadmanager.emoo.shared.singledownloadpage.BaseSingleDownloadComponent
import com.emoodownloadmanager.emoo.shared.storage.appsettings.BaseAppSettingsStorage
import com.emoodownloadmanager.emoo.shared.storage.ExtraDownloadSettingsStorage
import com.emoodownloadmanager.emoo.shared.ui.configurable.item.BooleanConfigurable
import com.emoodownloadmanager.emoo.shared.util.DownloadItemOpener
import com.emoodownloadmanager.emoo.shared.util.DownloadSystem
import com.emoodownloadmanager.emoo.shared.util.FileIconProvider
import com.emoodownloadmanager.emoo.shared.util.asToggledStringSource
import com.arkivanov.decompose.ComponentContext
import com.emoodownloadmanager.emoo.util.compose.asStringSource
import com.emoodownloadmanager.emoo.util.flow.mapTwoWayStateFlow
import kotlinx.coroutines.CoroutineScope

class AndroidSingleDownloadComponent(
    ctx: ComponentContext,
    downloadItemOpener: DownloadItemOpener,
    onDismiss: () -> Unit,
    downloadId: Long,
    extraDownloadSettingsStorage: ExtraDownloadSettingsStorage<AndroidExtraDownloadItemSettings>,
    downloadSystem: DownloadSystem,
    appSettings: BaseAppSettingsStorage,
    appRepository: BaseAppRepository,
    applicationScope: CoroutineScope,
    fileIconProvider: FileIconProvider,
    val comesFromExternalApplication: Boolean,
    downloadErrorDialogManager: DownloadErrorDialogManager,
) : BaseSingleDownloadComponent<AndroidExtraDownloadItemSettings>(
    ctx = ctx,
    downloadItemOpener = downloadItemOpener,
    onDismiss = onDismiss,
    downloadId = downloadId,
    extraDownloadSettingsStorage = extraDownloadSettingsStorage,
    downloadSystem = downloadSystem,
    appSettings = appSettings,
    appRepository = appRepository,
    applicationScope = applicationScope,
    fileIconProvider = fileIconProvider,
    downloadErrorDialogManager = downloadErrorDialogManager,
) {
    override val defaultShowPartInfo: Boolean = false
//    private val singleDownloadPageStateToPersist by lazy {
//        get<PageStatesStorage>().singleDownloadPageState
//    }
//    override fun setShowPartInfo(value: Boolean) {
//        super.setShowPartInfo(value)
//        singleDownloadPageStateToPersist.update {
//            it.copy {
//                SingleDownloadPageStateToPersist.showPartInfo.set(value)
//            }
//        }
//    }

    sealed interface Effects : BaseSingleDownloadComponent.Effects.Platform

    val onCompletion by lazy {
        listOf(
            BooleanConfigurable(
                title = Res.string.download_item_settings_show_download_completion_dialog.asStringSource(),
                description = Res.string.download_item_settings_show_download_completion_dialog_description.asStringSource(),
                backedBy = itemShouldShowCompletionDialog.mapTwoWayStateFlow(
                    map = {
                        it ?: globalShowCompletionDialog.value
                    },
                    unMap = { it }
                ),
                describe = {
                    it.asToggledStringSource()
                },
            ),
        )
    }

    data class Config(
        override val id: Long
    ) : BaseSingleDownloadComponent.Config
}


