package com.ebsolutions.applications.whoami.appuser.adapter.in.web;

import com.ebsolutions.applications.whoami.appuser.domain.AppUserNotFoundException;
import com.ebsolutions.applications.whoami.appuser.domain.EmailAddressTakenException;
import com.ebsolutions.applications.whoami.appuser.domain.InvalidAppUserException;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * The appuser module's business errors. Consulted before the global handler's catch-all (ADR 0007),
 * and its texts are fixed: exception messages never reach the client.
 */
@RestControllerAdvice(assignableTypes = AppUserController.class)
@Order(0)
class AppUserProblemHandler {

  @ExceptionHandler(EmailAddressTakenException.class)
  ProblemDetail emailAddressTaken() {
    ProblemDetail problem =
        ProblemDetail.forStatusAndDetail(
            HttpStatus.CONFLICT, "Another app user already has this email address");
    problem.setProperty("code", "EMAIL_ADDRESS_TAKEN");
    return problem;
  }

  @ExceptionHandler(AppUserNotFoundException.class)
  ProblemDetail notFound() {
    return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "No app user has this id");
  }

  /** A domain rule the contract's validation didn't catch: still the client's input. */
  @ExceptionHandler(InvalidAppUserException.class)
  ProblemDetail invalid() {
    return ProblemDetail.forStatusAndDetail(
        HttpStatus.BAD_REQUEST, "The request breaks one or more rules");
  }
}
