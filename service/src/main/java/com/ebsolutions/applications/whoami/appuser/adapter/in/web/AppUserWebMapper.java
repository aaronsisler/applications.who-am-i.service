package com.ebsolutions.applications.whoami.appuser.adapter.in.web;

import com.ebsolutions.applications.whoami.appuser.adapter.in.web.generated.model.AppUserResponse;
import com.ebsolutions.applications.whoami.appuser.adapter.in.web.generated.model.CreateAppUserRequest;
import com.ebsolutions.applications.whoami.appuser.application.port.in.AppUserView;
import com.ebsolutions.applications.whoami.appuser.application.port.in.CreateAppUserCommand;
import com.ebsolutions.applications.whoami.web.mapping.CommonWebMappings;
import org.mapstruct.Mapper;

/** Between the generated API models and the use cases' commands and read models (ADR 0015). */
@Mapper
interface AppUserWebMapper extends CommonWebMappings {

  CreateAppUserCommand toCommand(CreateAppUserRequest request);

  AppUserResponse toResponse(AppUserView user);
}
