package androidx.compose.ui

import kotlinx.coroutines.Dispatchers
import kotlin.coroutines.CoroutineContext

// replaces the class Compose compiles from its own file of this name, whose dispatcher posts to the Swing thread
fun getPostDelayedDispatcher(): CoroutineContext = Dispatchers.Unconfined
