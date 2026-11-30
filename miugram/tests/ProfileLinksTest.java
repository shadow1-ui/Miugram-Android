import org.telegram.messenger.MiugramProfileLinks;

/** Runs without Android or credentials: javac and java are sufficient. */
public final class ProfileLinksTest {
    private static void equal(Object expected, Object actual) {
        if (!java.util.Objects.equals(expected, actual)) {
            throw new AssertionError("Expected " + expected + ", got " + actual);
        }
    }
    public static void main(String[] args) {
        equal("https://t.me/Cat_123", MiugramProfileLinks.usernameLink("t.me", "Cat_123"));
        equal("https://example.org/name", MiugramProfileLinks.usernameLink("example.org", "name"));
        equal(null, MiugramProfileLinks.usernameLink("t.me", null));
        equal(null, MiugramProfileLinks.usernameLink("t.me", ""));
        equal(null, MiugramProfileLinks.usernameLink(null, "name"));
        equal(null, MiugramProfileLinks.usernameLink("", "name"));
        equal("1234567890123", MiugramProfileLinks.userId(1234567890123L));
        equal(null, MiugramProfileLinks.userId(0));
        equal(null, MiugramProfileLinks.userId(-1));
        System.out.println("Profile link and ID helpers: OK (not a UI test)");
    }
}
