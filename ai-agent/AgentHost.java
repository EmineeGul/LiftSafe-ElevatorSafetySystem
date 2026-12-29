import java.io.PrintStream;
import org.springframework.boot.loader.launch.JarLauncher;

// Closing the parent pipe also triggers Spring's normal shutdown hooks.
class AgentHost {
    public static void main(String[] args) throws Exception {
        System.setOut(new PrintStream("spring.log"));
        System.setErr(System.out);
        Thread watcher = new Thread(() -> {
            try { System.in.read(); } catch (Exception ignored) {}
            System.exit(0);
        });
        watcher.setDaemon(true);
        watcher.start();
        JarLauncher.main(args);
    }
}
