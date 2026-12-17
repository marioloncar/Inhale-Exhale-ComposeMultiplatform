package com.autogenie.inhaleexhale

import androidx.compose.ui.window.ComposeUIViewController
import com.autogenie.inhaleexhale.app.App
import com.autogenie.inhaleexhale.app.di.initKoin
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController {
    initKoin()
    return ComposeUIViewController { App() }
}
