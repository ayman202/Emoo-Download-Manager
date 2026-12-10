package com.emoodownloadmanager.emoo.android.util

import com.emoodownloadmanager.emoo.shared.util.DefinedPaths
import okio.Path

class AndroidDefinedPaths(
    dataDir: Path,
) : DefinedPaths(
    dataDir = dataDir
) {
    val onboardingFile = pagesStateDir.resolve("onboarding.json")
    val homePageFile = pagesStateDir.resolve("home.json")
    val browserBookmarksFile = pagesStateDir.resolve("browser_bookmarks.json")
}
