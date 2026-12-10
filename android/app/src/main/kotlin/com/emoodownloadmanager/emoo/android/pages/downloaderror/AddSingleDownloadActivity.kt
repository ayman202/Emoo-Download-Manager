package com.emoodownloadmanager.emoo.android.pages.downloaderror

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.compose.runtime.LaunchedEffect
import com.emoodownloadmanager.emoo.android.util.EmooDMAppManager
import com.emoodownloadmanager.emoo.android.util.AndroidDownloadItemOpener
import com.emoodownloadmanager.emoo.android.util.activity.EmooDMActivity
import com.emoodownloadmanager.emoo.android.util.activity.HandleActivityEffects
import com.emoodownloadmanager.emoo.android.util.activity.getSerializedExtra
import com.emoodownloadmanager.emoo.android.util.activity.putSerializedExtra
import com.emoodownloadmanager.emoo.shared.downloaderinui.DownloaderInUiRegistry
import com.emoodownloadmanager.emoo.shared.downloaderror.DownloadErrorComponent
import com.emoodownloadmanager.emoo.shared.pagemanager.DownloadErrorDialogManager
import com.emoodownloadmanager.emoo.shared.storage.ILastSavedLocationsStorage
import com.emoodownloadmanager.emoo.shared.storage.ISelectQueueStorage
import com.emoodownloadmanager.emoo.shared.util.*
import com.emoodownloadmanager.emoo.shared.util.category.CategoryManager
import com.emoodownloadmanager.emoo.downloader.queue.QueueManager
import kotlinx.coroutines.delay
import kotlinx.serialization.json.Json
import org.koin.core.component.inject
import kotlin.time.Duration.Companion.milliseconds

class DownloadErrorActivity : EmooDMActivity() {
    private val json: Json by inject()
    private val downloadSystem: DownloadSystem by inject()
    private val appManager: EmooDMAppManager by inject()
    private val downloadItemOpener: AndroidDownloadItemOpener by inject()
    private val downloadErrorDialogManager: DownloadErrorDialogManager by inject()
    private val downloaderInUiRegistry: DownloaderInUiRegistry by inject()
    private val lastSavedLocationsStorage: ILastSavedLocationsStorage by inject()
    private val selectQueueStorage: ISelectQueueStorage by inject()
    private val queueManager: QueueManager by inject()
    private val categoryManager: CategoryManager by inject()
    private val iconProvider: FileIconProvider by inject()
    private val appContext: Context by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val config = getComponentConfig(intent)
        if (config == null) {
            finish()
            return
        }
        val myRetainedComponent = myRetainedComponent {
            // TODO consider use a factory to create DownloadErrorComponent
            // we may create memory leaks if we accidentally pass Activity::this into the component lambdas
            val closeDownloadErrorDialog = {
                this@myRetainedComponent.finishActivityAction()
            }
            DownloadErrorComponent(
                ctx = it,
                config = config,
                onClose = closeDownloadErrorDialog,
            )
        }
        val downloadErrorComponent = myRetainedComponent.component
        setEmooDMContent {
            myRetainedComponent.HandleActivityEffects()
            val dialogState = rememberResponsiveDialogState(false)
            dialogState.OnFullyDismissed {
                downloadErrorComponent.onClose()
            }
            LaunchedEffect(Unit) {
                // animate open after activity becomes fully open
                // is there a better way?
                delay(10.milliseconds)
                dialogState.show()
            }
            val onDismiss = { dialogState.hide() }
            ResponsiveDialog(
                dialogState,
                onDismiss
            ) {
                DownloadErrorDialog(downloadErrorComponent, onDismiss)
            }
        }
    }

    private fun getComponentConfig(intent: Intent): DownloadErrorComponent.DownloadErrorConfig? {
        return runCatching {
            with(json) {
                intent.getSerializedExtra<DownloadErrorComponent.DownloadErrorConfig>(COMPONENT_CONFIG_KEY)
            }
        }.onFailure {
            it.printStackTrace()
        }.getOrNull()
    }

    companion object {
        const val COMPONENT_CONFIG_KEY = "ComponentConfig"
        fun createIntent(
            context: Context,
            config: DownloadErrorComponent.DownloadErrorConfig,
            json: Json,
        ): Intent {
            val intent = Intent(
                context,
                DownloadErrorActivity::class.java,
            )
            with(json) {
                intent.putSerializedExtra(COMPONENT_CONFIG_KEY, config)
            }
            return intent
        }
    }
}
