package com.autogenie.inhaleexhale.core.coroutines

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Lives as long as the app process. For short writes that must finish even after the
 * screen that started them is gone (e.g. saving a session from `ViewModel.onCleared`).
 */
class ApplicationScope : CoroutineScope by CoroutineScope(SupervisorJob() + Dispatchers.Default)
