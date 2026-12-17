Feature: F2 beans registered by F2's registrar answer over HTTP
  Background:
    Given I start a valid spring application context

  Scenario: Registrar: a function declared through a typealias
    When Raw: I send "POST" to "/registrarAliasFunction" with body "{\"name\":\"a\",\"count\":1}" and content type "application/json"
    Then Raw: The response status is 200
    And Raw: The response body contains "\"name\":\"renamed\""

  Scenario: Registrar: a function declared through a sub-interface of F2Function
    When Raw: I send "POST" to "/registrarDecideFunction" with body "{\"name\":\"a\",\"count\":1}" and content type "application/json"
    Then Raw: The response status is 200
    And Raw: The response body contains "\"count\":2"

  Scenario: Registrar: a single supplier
    When Raw: I send "GET" to "/registrarSupplierSingle"
    Then Raw: The response status is 200
    And Raw: The response body contains "\"name\":\"single\""

  Scenario: Registrar: a consumer
    When Raw: I send "POST" to "/registrarConsumer" with body "{\"name\":\"a\",\"count\":1}" and content type "application/json"
    Then Raw: The response status is 202
