package com.emoodownloadmanager.emoo.shared.pagemanager

import com.emoodownloadmanager.emoo.shared.pages.adddownload.AddDownloadCredentialsInUiProps
import com.emoodownloadmanager.emoo.shared.pages.adddownload.ImportOptions

interface AddDownloadDialogManager {
    fun closeAddDownloadDialog()
    fun openAddDownloadDialog(
        links: List<AddDownloadCredentialsInUiProps>,
        importOptions: ImportOptions = ImportOptions(),
    )
}
