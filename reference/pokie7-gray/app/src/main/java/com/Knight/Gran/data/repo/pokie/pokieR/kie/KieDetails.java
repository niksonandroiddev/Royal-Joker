package com.Knight.Gran.data.repo.pokie.pokieR.kie;

import static com.Knight.Gran.utils.content.Content.pokie;

import android.os.Bundle;

public class KieDetails {
    private final Bundle mOriginalBundle;

    private static final String KEY_INSTALL_REFERRER = pokie(new int[]{
            105,110,115,116,97,108,108,95,114,101,102,101,114,114,101,114
    });

    private static final String KEY_REFERRER_CLICK_TIMESTAMP = pokie(new int[]{
            114,101,102,101,114,114,101,114,95,
            99,108,105,99,107,95,
            116,105,109,101,115,116,97,109,112,95,
            115,101,99,111,110,100,115
    });

    private static final String KEY_INSTALL_BEGIN_TIMESTAMP = pokie(new int[]{
            105,110,115,116,97,108,108,95,
            98,101,103,105,110,95,
            116,105,109,101,115,116,97,109,112,95,
            115,101,99,111,110,100,115
    });

    public KieDetails(Bundle referrerBundle) {
        mOriginalBundle = referrerBundle;
    }

    public String getInstallReferrer() {
        return mOriginalBundle.getString(KEY_INSTALL_REFERRER);
    }

    public long getReferrerClickTimestampSeconds() {
        return mOriginalBundle.getLong(KEY_REFERRER_CLICK_TIMESTAMP);
    }

    public long getInstallBeginTimestampSeconds() {
        return mOriginalBundle.getLong(KEY_INSTALL_BEGIN_TIMESTAMP);
    }
}
