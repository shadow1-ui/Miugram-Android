package org.telegram.messenger;

/** Small, Android-independent helpers for copying profile information. */
public final class MiugramProfileLinks {
    private MiugramProfileLinks() {}

    /** A public username link can stop working if the username changes. */
    public static String usernameLink(String linkPrefix, String username) {
        if (linkPrefix == null || linkPrefix.isEmpty() || username == null || username.isEmpty()) {
            return null;
        }
        return "https://" + linkPrefix + "/" + username;
    }

    /** An ID is not a generally resolvable link to a Telegram profile. */
    public static String userId(long userId) {
        return userId > 0 ? Long.toString(userId) : null;
    }
}
