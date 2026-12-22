package com.nuvio.tv.ui.components

import android.content.pm.PackageManager
import android.os.SystemClock
import android.view.KeyEvent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.node.RootForTest
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull

/**
 * Makes the TV-style buttons and cards answer a finger tap on phones and tablets.
 *
 * Those components were built for a remote and ignore touch. On a device that is not a TV, a tap
 * that nothing else handled finds the smallest control under the finger and presses it: it uses the
 * control's own click action if it has one, otherwise it focuses it and sends the remote's centre
 * button. On a TV this does nothing at all (the content is drawn without the wrapper), so the
 * remote path is exactly what it was.
 */
@OptIn(InternalComposeUiApi::class, androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
fun TouchClickBridge(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val isTelevision = remember {
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
    }
    if (isTelevision) {
        content()
        return
    }
    val view = LocalView.current
    val slop = LocalViewConfiguration.current.touchSlop
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Final)
                    val up = waitForUpOrCancellation(pass = PointerEventPass.Final) ?: return@awaitEachGesture
                    // Something else already used this tap (a normal button, a scroll, a text box).
                    if (down.isConsumed || up.isConsumed) return@awaitEachGesture
                    if ((up.position - down.position).getDistance() > slop) return@awaitEachGesture
                    pressControlAt(view as? RootForTest, view, up.position)
                }
            }
    ) {
        content()
    }
}

private fun pressControlAt(root: RootForTest?, view: android.view.View, point: Offset) {
    val rootNode = root?.semanticsOwner?.rootSemanticsNode ?: return
    var best: SemanticsNode? = null
    var bestArea = Float.MAX_VALUE
    fun visit(node: SemanticsNode) {
        if (node.layoutInfo.isPlaced && node.boundsInRoot.contains(point)) {
            val config = node.config
            val usable = (config.contains(SemanticsActions.OnClick) || config.contains(SemanticsActions.RequestFocus)) &&
                !config.contains(SemanticsProperties.Disabled)
            if (usable) {
                val area = node.boundsInRoot.width * node.boundsInRoot.height
                if (area <= bestArea) {
                    best = node
                    bestArea = area
                }
            }
        }
        node.children.forEach(::visit)
    }
    visit(rootNode)
    val target = best ?: return
    val onClick = target.config.getOrNull(SemanticsActions.OnClick)?.action
    if (onClick != null) {
        onClick()
        return
    }
    target.config.getOrNull(SemanticsActions.RequestFocus)?.action?.invoke()
    val now = SystemClock.uptimeMillis()
    view.dispatchKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_CENTER, 0))
    view.dispatchKeyEvent(KeyEvent(now, now + 40, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DPAD_CENTER, 0))
}
