package xtr.compound

import android.content.Context
import android.util.AttributeSet
import android.view.SurfaceView

/** SurfaceView that forwards pointer capture state changes to host delegates. */
class CompoundSurfaceView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : SurfaceView(context, attrs, defStyleAttr) {
    var onPointerCaptureChangedListener: ((Boolean) -> Unit)? = null

    override fun onPointerCaptureChange(hasCapture: Boolean) {
        super.onPointerCaptureChange(hasCapture)
        onPointerCaptureChangedListener?.invoke(hasCapture)
    }
}
