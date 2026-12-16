package f2.feature.cloudevent.storming

import f2.dsl.cqrs.Command

data class DeleteUserCommand(val id: String) : Command
