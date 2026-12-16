package f2.client.domain

/** A realm a client signs in to with its secret. Not a data class: its generated `toString` would print it. */
class AuthRealmClientSecret(
    override val serverUrl: String,
    override val realmId: RealmId,
    override val clientId: String,
    override val redirectUrl: String? = null,
    val clientSecret: String,
    val isPublic: Boolean = false,
): AuthRealm(serverUrl, realmId, clientId, redirectUrl) {
    override fun toString(): String =
        "AuthRealmClientSecret(serverUrl=$serverUrl, realmId=$realmId, clientId=$clientId, isPublic=$isPublic)"
}
