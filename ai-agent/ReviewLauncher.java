import java.io.FilePermission;
import java.net.SocketPermission;
import java.security.Permission;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

// JDK 17 only. Refuse to discover tests if containment is absent.
public final class ReviewLauncher {
    @SuppressWarnings("removal")
    static void denied(Permission permission) {
        try {
            System.getSecurityManager().checkPermission(permission);
        } catch (SecurityException expected) {
            return;
        }
        throw new IllegalStateException("unsafe permission");
    }

    public static void main(String[] args) {
        if (Runtime.version().feature() != 17) throw new IllegalStateException();
        denied(new RuntimePermission("getenv.GROQ_API_KEY"));
        denied(new RuntimePermission("getenv.PGPASSWORD"));
        denied(new RuntimePermission("getenv.DATABASE_URL"));
        denied(new SocketPermission("192.0.2.1:443", "connect"));
        denied(new FilePermission("/var/run/docker.sock", "read,write"));
        denied(new FilePermission("/etc/shadow", "read"));
        denied(new FilePermission("/input/ReviewTest.java", "write"));
        denied(new SocketPermission("127.0.0.1:5432", "connect"));
        denied(new FilePermission("../secret", "read"));
        denied(new FilePermission("output", "write"));
        denied(new FilePermission("command", "execute"));
        denied(new RuntimePermission("setSecurityManager"));
        var request = LauncherDiscoveryRequestBuilder.request()
            .selectors(selectClass("com.liftsafe.service.ReviewTest")).build();
        var listener = new SummaryGeneratingListener();
        LauncherFactory.create().execute(request, listener);
        var s = listener.getSummary();
        if (s.getTestsFoundCount() != 1 || s.getTestsStartedCount() != 1 || s.getContainersFailedCount() != 0)
            throw new IllegalStateException("discovery");
        if (s.getTestsSucceededCount() == 1) System.out.println("PASS");
        else if (s.getTestsFailedCount() == 1 && s.getFailures().size() == 1
                 && s.getFailures().get(0).getException() instanceof org.opentest4j.AssertionFailedError)
            System.out.println("ASSERTION");
        else throw new IllegalStateException("execution", s.getFailures().isEmpty() ? null :
                                              s.getFailures().get(0).getException());
    }
}
