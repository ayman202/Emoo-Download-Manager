package com.emoodownloadmanager.emoo.desktop.pages.category

import com.emoodownloadmanager.emoo.shared.pagemanager.CategoryDialogManager
import com.emoodownloadmanager.emoo.shared.pages.category.CategoryComponent
import kotlinx.coroutines.flow.StateFlow

interface DesktopCategoryDialogManager : CategoryDialogManager {
    val openedCategoryDialogs: StateFlow<List<CategoryComponent>>
    fun closeCategoryDialog(categoryId: Long)
}
