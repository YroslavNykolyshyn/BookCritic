package com.bc.bookcritic.nav3.bottom_nav

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.navigation3.runtime.NavKey
import com.bc.core.R
import com.bc.core.navigation.Home
import com.bc.core.navigation.Library

sealed class BottomBarItem(
    val key: NavKey,
    val label: String,
    val icon: @Composable () -> Painter,
) {
    data object HomeBottomBarItem : BottomBarItem(
        key = Home,
        label = "Home",
        icon = {
            rememberVectorPainter(Icons.Outlined.Home)
        },
    )

    data object LibraryBottomBarItem : BottomBarItem(
        key = Library,
        label = "Library",
        icon = {
            painterResource(R.drawable.ic_library)
        },
    )

    companion object {
        val bottomBarItems = listOf(
            HomeBottomBarItem,
            LibraryBottomBarItem,
        )
    }
}