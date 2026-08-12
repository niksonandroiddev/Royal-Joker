package com.Knight.Gran.data.repo.pokie.pokieR.kie;

import static com.Knight.Gran.utils.content.Content.pokie;
import static java.lang.annotation.RetentionPolicy.SOURCE;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;

import androidx.annotation.IntDef;
import androidx.annotation.NonNull;

import java.lang.annotation.Retention;
import java.util.List;

class KieClientImpl extends KieClient {
    private static final int PLAY_STORE_MIN_APP_VER = 80837300;

    private static final String SERVICE_PACKAGE_NAME = pokie(new int[]{
            99,111,109,46,97,110,100,114,111,105,100,46,118,101,110,100,105,110,103
    });

    private static final String SERVICE_NAME = pokie(new int[]{
            99,111,109,46,103,111,111,103,108,101,46,97,110,100,114,111,105,100,46,102,105,110,115,107,121,46,
            101,120,116,101,114,110,97,108,114,101,102,101,114,114,101,114,46,71,101,116,73,110,115,116,97,108,
            108,82,101,102,101,114,114,101,114,83,101,114,118,105,99,101
    });

    private static final String SERVICE_ACTION_NAME = pokie(new int[]{
            99,111,109,46,103,111,111,103,108,101,46,97,110,100,114,111,105,100,46,102,105,110,115,107,121,46,
            66,73,78,68,95,71,69,84,95,73,78,83,84,65,76,76,95,82,69,70,69,82,82,69,82,95,83,69,82,86,73,67,69
    });

    @IntDef({
            ClientState.DISCONNECTED,
            ClientState.CONNECTING,
            ClientState.CONNECTED,
            ClientState.CLOSED
    })
    @Retention(SOURCE)
    public @interface ClientState {
        int DISCONNECTED = 0;
        int CONNECTING = 1;
        int CONNECTED = 2;
        int CLOSED = 3;
    }

    private @ClientState int mClientState = ClientState.DISCONNECTED;

    private final Context mApplicationContext;

    private KieService mService;

    private ServiceConnection mServiceConnection;

    public KieClientImpl(@NonNull Context context) {
        mApplicationContext = context.getApplicationContext();
    }

    @Override
    public boolean isReady() {
        return mClientState == ClientState.CONNECTED && mService != null && mServiceConnection != null;
    }

    @Override
    public void startConnection(@NonNull KieStateListener listener) {
        if (isReady()) {
            listener.onInstallReferrerSetupFinished(InstallReferrerResponse.OK);
            return;
        }

        if (mClientState == ClientState.CONNECTING) {
            listener.onInstallReferrerSetupFinished(InstallReferrerResponse.DEVELOPER_ERROR);
            return;
        }

        if (mClientState == ClientState.CLOSED) {
            listener.onInstallReferrerSetupFinished(InstallReferrerResponse.DEVELOPER_ERROR);
            return;
        }

        mServiceConnection = new InstallReferrerServiceConnection(listener);
        Intent serviceIntent = new Intent(SERVICE_ACTION_NAME);
        serviceIntent.setComponent(new ComponentName(SERVICE_PACKAGE_NAME, SERVICE_NAME));

        List<ResolveInfo> intentServices =
                mApplicationContext.getPackageManager().queryIntentServices(serviceIntent, 0);

        if (!intentServices.isEmpty()) {
            ResolveInfo resolveInfo = intentServices.get(0);
            if (resolveInfo.serviceInfo != null) {
                String packageName = resolveInfo.serviceInfo.packageName;
                String className = resolveInfo.serviceInfo.name;
                if (SERVICE_PACKAGE_NAME.equals(packageName)
                        && className != null
                        && isPlayStoreCompatible()) {

                    Intent explicitServiceIntent = new Intent(serviceIntent);
                    boolean connectionResult =
                            mApplicationContext.bindService(
                                    explicitServiceIntent, mServiceConnection, Context.BIND_AUTO_CREATE);

                    if (!connectionResult) {
                        mClientState = ClientState.DISCONNECTED;
                        listener.onInstallReferrerSetupFinished(InstallReferrerResponse.SERVICE_UNAVAILABLE);
                    }
                } else {
                    mClientState = ClientState.DISCONNECTED;
                    listener.onInstallReferrerSetupFinished(InstallReferrerResponse.FEATURE_NOT_SUPPORTED);
                }
                return;
            }
        }

        mClientState = ClientState.DISCONNECTED;
        listener.onInstallReferrerSetupFinished(InstallReferrerResponse.FEATURE_NOT_SUPPORTED);
    }

    @Override
    public void endConnection() {
        mClientState = ClientState.CLOSED;
        if (mServiceConnection != null) {
            mApplicationContext.unbindService(mServiceConnection);
            mServiceConnection = null;
        }
        mService = null;
    }

    @Override
    public KieDetails getInstallReferrer() throws RemoteException {
        if (!isReady()) {
            throw new IllegalStateException(
                    pokie(new int[]{
                            83,101,114,118,105,99,101,32,110,111,116,32,99,111,110,110,101,99,116,101,100,46,32,80,108,101,97,
                            115,101,32,115,116,97,114,116,32,97,32,99,111,110,110,101,99,116,105,111,110,32,98,101,102,111,114,
                            101,32,117,115,105,110,103,32,116,104,101,32,115,101,114,118,105,99,101,46
                    })
            );
        }

        Bundle paramsBundle = new Bundle();
        paramsBundle.putString(
                pokie(new int[]{112,97,99,107,97,103,101,95,110,97,109,101}),
                mApplicationContext.getPackageName()
        );

        try {
            return new KieDetails(mService.getInstallReferrer(paramsBundle));
        } catch (RemoteException e) {
            mClientState = ClientState.DISCONNECTED;
            throw e;
        }
    }

    private boolean isPlayStoreCompatible() {
        PackageManager mPm = mApplicationContext.getPackageManager();
        try {
            PackageInfo info = mPm.getPackageInfo(SERVICE_PACKAGE_NAME, PackageManager.GET_META_DATA);
            int versionCode = info.versionCode;
            return versionCode >= PLAY_STORE_MIN_APP_VER;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    private final class InstallReferrerServiceConnection implements ServiceConnection {
        private final KieStateListener mListener;

        private InstallReferrerServiceConnection(@NonNull KieStateListener listener) {
            mListener = listener;
        }

        @Override
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            mService = KieService.Stub.asInterface(iBinder);
            mClientState = ClientState.CONNECTED;
            mListener.onInstallReferrerSetupFinished(InstallReferrerResponse.OK);
        }

        @Override
        public void onServiceDisconnected(ComponentName componentName) {
            mService = null;
            mClientState = ClientState.DISCONNECTED;
            mListener.onInstallReferrerServiceDisconnected();
        }
    }
}
