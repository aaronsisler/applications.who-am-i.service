package com.ebsolutions.applications.whoami.operations;

import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

import com.ebsolutions.applications.whoami.TestcontainersConfiguration;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/** The full application on a random port, against a Postgres container (ADR 0003, 0004). */
@CucumberContextConfiguration
@SpringBootTest(webEnvironment = RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
public class OperationsCucumberConfiguration {}
