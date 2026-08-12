package com.Knight.Gran.data.repo.pokie.pokieR.kie;

import static com.Knight.Gran.utils.content.Content.pokie;

import android.content.Context;
import android.os.RemoteException;

import androidx.annotation.IntDef;
import androidx.annotation.NonNull;
import androidx.annotation.UiThread;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

public abstract class KieClient {

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({
            InstallReferrerResponse.SERVICE_DISCONNECTED,
            InstallReferrerResponse.OK,
            InstallReferrerResponse.SERVICE_UNAVAILABLE,
            InstallReferrerResponse.FEATURE_NOT_SUPPORTED,
            InstallReferrerResponse.DEVELOPER_ERROR
    })
    public @interface InstallReferrerResponse {
        int SERVICE_DISCONNECTED = -1;
        int OK = 0;
        int SERVICE_UNAVAILABLE = 1;
        int FEATURE_NOT_SUPPORTED = 2;
        int DEVELOPER_ERROR = 3;
    }

    public static final class Builder {
        private final Context mContext;

        private Builder(Context context) {
            mContext = context;
        }

        @UiThread
        public KieClient build() {
            if (mContext == null) {
                throw new IllegalArgumentException(pokie(new int[]{
                        80,108,101,97,115,101,32,112,114,111,118,105,100,101,32,97,32,118,97,108,105,100,32,67,111,110,116,101,120,116,46
                }));
            }

            return new KieClientImpl(mContext);
        }
    }

    @UiThread
    public static Builder newBuilder(@NonNull Context context) {
        return new Builder(context);
    }

    @UiThread
    public abstract boolean isReady();

    @UiThread
    public abstract void startConnection(@NonNull final KieStateListener listener);

    @UiThread
    public abstract void endConnection();

    @UiThread
    public abstract KieDetails getInstallReferrer() throws RemoteException;
}
