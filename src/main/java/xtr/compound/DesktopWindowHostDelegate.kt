package xtr.compound

import android.view.InputEvent
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.SurfaceView
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout

/** Handle to one hosted desktop window exposed to host integration delegates. */
interface HostedWindowHandle {
    val displayId: Int
    val packageName: String
    val title: CharSequence
    val surfaceView: SurfaceView
    val overlayContainer: FrameLayout
    val titlebarExtraContainer: LinearLayout
    val rootView: View
    val surfaceWidth: Int
    val surfaceHeight: Int
    val isMinimized: Boolean
    val isMaximized: Boolean
    val isFullscreen: Boolean
    val isClosed: Boolean

    fun focus()
    fun toggleMaximize()
    fun setFullscreen(fullscreen: Boolean)
    fun close()
    fun injectEventToDisplay(event: InputEvent)
}

/** Optional host integration callbacks for window lifecycle and input interception. */
interface DesktopWindowHostDelegate {
    fun onWindowCreated(window: HostedWindowHandle) {}
    fun onWindowDisplayReady(window: HostedWindowHandle, displayId: Int, width: Int, height: Int) {}
    fun onWindowResized(window: HostedWindowHandle, width: Int, height: Int) {}
    fun onWindowFocused(window: HostedWindowHandle?) {}
    fun onWindowMinimized(window: HostedWindowHandle) {}
    fun onWindowRestored(window: HostedWindowHandle) {}
    fun onWindowFullscreenChanged(window: HostedWindowHandle, fullscreen: Boolean) {}
    fun onWindowClosed(window: HostedWindowHandle) {}

    fun onWindowTouchEvent(window: HostedWindowHandle, view: View, event: MotionEvent): Boolean = false
    fun onWindowGenericMotionEvent(window: HostedWindowHandle, view: View, event: MotionEvent): Boolean = false
    fun onWindowKeyEvent(window: HostedWindowHandle, view: View?, keyCode: Int, event: KeyEvent): Boolean = false
    fun onWindowCapturedPointerEvent(window: HostedWindowHandle, view: View, event: MotionEvent): Boolean = false
    fun onWindowPointerCaptureChanged(window: HostedWindowHandle, hasCapture: Boolean) {}
}
