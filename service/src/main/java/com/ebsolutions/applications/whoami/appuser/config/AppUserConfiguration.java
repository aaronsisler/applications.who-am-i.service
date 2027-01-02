package com.ebsolutions.applications.whoami.appuser.config;

import com.ebsolutions.applications.whoami.appuser.application.port.in.CreateAppUserUseCase;
import com.ebsolutions.applications.whoami.appuser.application.port.in.GetAppUserUseCase;
import com.ebsolutions.applications.whoami.appuser.application.port.out.AppUserStore;
import com.ebsolutions.applications.whoami.appuser.application.service.CreateAppUserService;
import com.ebsolutions.applications.whoami.appuser.application.service.GetAppUserService;
import java.time.Clock;
import java.util.Objects;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * The only place the appuser use cases meet Spring. Each use case is wrapped in a decorator that
 * runs it in a transaction, so the application layer needs no Spring annotations (ADR 0001).
 */
@Configuration(proxyBeanMethods = false)
class AppUserConfiguration {

  @Bean
  CreateAppUserUseCase createAppUserUseCase(
      AppUserStore store, Clock clock, PlatformTransactionManager transactionManager) {
    CreateAppUserUseCase service = new CreateAppUserService(store, clock);
    TransactionTemplate transaction = new TransactionTemplate(transactionManager);
    return command -> Objects.requireNonNull(transaction.execute(_ -> service.create(command)));
  }

  @Bean
  GetAppUserUseCase getAppUserUseCase(
      AppUserStore store, PlatformTransactionManager transactionManager) {
    GetAppUserUseCase service = new GetAppUserService(store);
    TransactionTemplate transaction = new TransactionTemplate(transactionManager);
    transaction.setReadOnly(true);
    return id -> Objects.requireNonNull(transaction.execute(_ -> service.get(id)));
  }
}
