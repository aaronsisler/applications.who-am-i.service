package com.ebsolutions.applications.whoami.appuser.application.port.in;

import com.ebsolutions.applications.whoami.appuser.domain.AppUserId;
import com.ebsolutions.applications.whoami.appuser.domain.AppUserNotFoundException;

public interface GetAppUserUseCase {

  /**
   * @throws AppUserNotFoundException if no app user has the id
   */
  AppUserView get(AppUserId id);
}
