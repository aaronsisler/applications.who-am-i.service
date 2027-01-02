package com.ebsolutions.applications.whoami.appuser.application.port.in;

/** The details of a new app user, as the client sent them; the domain applies the rules. */
public record CreateAppUserCommand(String emailAddress, String firstName, String lastName) {}
