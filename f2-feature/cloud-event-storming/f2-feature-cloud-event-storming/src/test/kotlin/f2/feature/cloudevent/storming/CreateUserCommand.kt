package f2.feature.cloudevent.storming

import f2.dsl.cqrs.Command

data class CreateUserCommand(val name: String, val age: Int) : Command
