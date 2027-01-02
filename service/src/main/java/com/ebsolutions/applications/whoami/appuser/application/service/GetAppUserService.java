package com.ebsolutions.applications.whoami.appuser.application.service;

import com.ebsolutions.applications.whoami.appuser.application.port.in.AppUserView;
import com.ebsolutions.applications.whoami.appuser.application.port.in.GetAppUserUseCase;
import com.ebsolutions.applications.whoami.appuser.application.port.out.AppUserStore;
import com.ebsolutions.applications.whoami.appuser.domain.AppUserId;
import com.ebsolutions.applications.whoami.appuser.domain.AppUserNotFoundException;

public class GetAppUserService implements GetAppUserUseCase {

  private final AppUserStore store;

  public GetAppUserService(AppUserStore store) {
    this.store = store;
  }

  @Override
  public AppUserView get(AppUserId id) {
    return store.findById(id).orElseThrow(AppUserNotFoundException::new);
  }
}
