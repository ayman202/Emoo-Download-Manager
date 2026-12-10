package com.emoodownloadmanager.emoo.desktop.utils
//
//import com.emoodownloadmanager.emoo.debugboard.core.plugin.watcher.RemoveWatch
//import kotlinx.coroutines.CoroutineScope
//import kotlinx.coroutines.job
//
//fun RemoveWatch.inScope(scope: CoroutineScope) {
//    val removeWatch = this
//    scope.coroutineContext.job.invokeOnCompletion {
//        removeWatch()
//    }
//}