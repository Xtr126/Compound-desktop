package xtr.compound.server;

import android.os.IBinder;
import android.os.ServiceManager;
import android.view.IWindowManager;

import java.lang.reflect.Method;

/** Checked access to WindowManager's system global-actions operation. */
final class GlobalActionsCompat {
    private GlobalActionsCompat() { }

    static void show() throws ReflectiveOperationException {
        IBinder binder = ServiceManager.getService("window");
        Object windowManager = binder != null ? IWindowManager.Stub.asInterface(binder) : null;
        if (windowManager == null) throw new IllegalStateException("Window manager service is unavailable");
        Method showGlobalActions = windowManager.getClass().getMethod("showGlobalActions");
        showGlobalActions.setAccessible(true);
        showGlobalActions.invoke(windowManager);
    }
}
