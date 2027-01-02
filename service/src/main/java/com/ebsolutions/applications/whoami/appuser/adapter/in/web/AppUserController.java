package com.ebsolutions.applications.whoami.appuser.adapter.in.web;

import com.ebsolutions.applications.whoami.appuser.adapter.in.web.generated.api.AppUsersApi;
import com.ebsolutions.applications.whoami.appuser.adapter.in.web.generated.model.AppUserResponse;
import com.ebsolutions.applications.whoami.appuser.adapter.in.web.generated.model.CreateAppUserRequest;
import com.ebsolutions.applications.whoami.appuser.application.port.in.AppUserView;
import com.ebsolutions.applications.whoami.appuser.application.port.in.CreateAppUserUseCase;
import com.ebsolutions.applications.whoami.appuser.application.port.in.GetAppUserUseCase;
import com.ebsolutions.applications.whoami.appuser.domain.AppUserId;
import java.net.URI;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/** Mappings and validation come from the generated interface (ADR 0021). */
@RestController
@RequiredArgsConstructor
class AppUserController implements AppUsersApi {

  private final CreateAppUserUseCase createAppUserUseCase;
  private final GetAppUserUseCase getAppUserUseCase;
  private final AppUserWebMapper mapper;

  @Override
  public ResponseEntity<AppUserResponse> createAppUser(CreateAppUserRequest request) {
    AppUserView user = createAppUserUseCase.create(mapper.toCommand(request));
    URI location =
        ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(user.id())
            .toUri();
    return ResponseEntity.created(location).body(mapper.toResponse(user));
  }

  @Override
  public ResponseEntity<AppUserResponse> getAppUser(UUID id) {
    return ResponseEntity.ok(mapper.toResponse(getAppUserUseCase.get(new AppUserId(id))));
  }
}
