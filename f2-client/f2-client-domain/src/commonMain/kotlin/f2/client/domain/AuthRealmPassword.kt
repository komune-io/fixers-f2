package f2.client.domain

/** A realm a user signs in to with a password. Not a data class: its generated `toString` would print it. */
class AuthRealmPassword(
    override val serverUrl: String,
    override val realmId: RealmId,
    override val redirectUrl: String,
    override val clientId: String,
    val username: String,
    val password: String,
): AuthRealm(serverUrl, realmId, clientId, redirectUrl) {
    override fun toString(): String =
        "AuthRealmPassword(serverUrl=$serverUrl, realmId=$realmId, clientId=$clientId, username=$username)"
}
