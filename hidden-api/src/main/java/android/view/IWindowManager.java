package android.view;

import android.graphics.Point;
import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.RemoteException;

public interface IWindowManager extends IInterface {
    int getBaseDisplayDensity(int displayId) throws RemoteException;
    void getBaseDisplaySize(int displayId, Point baseSize)  throws RemoteException;

    abstract class Stub extends Binder implements IWindowManager {
        public static IWindowManager asInterface(IBinder obj) {
            throw new RuntimeException("Stub!");
        }
    }
}
