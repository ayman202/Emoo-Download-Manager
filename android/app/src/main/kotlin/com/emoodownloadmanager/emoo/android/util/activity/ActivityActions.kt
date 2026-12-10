package com.emoodownloadmanager.emoo.android.util.activity

import android.content.Intent
import com.emoodownloadmanager.emoo.shared.util.mvi.ContainsEffects

interface ActivityActions {
    fun startActivityAction(intent: Intent)
    fun finishActivityAction()
}
