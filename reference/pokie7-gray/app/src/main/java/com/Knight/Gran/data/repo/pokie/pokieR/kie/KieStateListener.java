package com.Knight.Gran.data.repo.pokie.pokieR.kie;

public interface KieStateListener {
  void onInstallReferrerSetupFinished(@KieClient.InstallReferrerResponse int responseCode);
  void onInstallReferrerServiceDisconnected();
}
