package com.clearledger.testsupport;

import com.clearledger.fde.BankClient;
import com.clearledger.fde.Config;
import java.io.IOException;
import java.net.ServerSocket;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;

/**
 * Makes sure a ClearLedger bank is running for tests.
 *
 * <p>If one already answers at CLEARLEDGER_API_URL (you started ./bank), tests use it.
 * Otherwise this starts the Python simulator on a free port for the test run and stops it
 * at the end. Either way the bank client is pointed at it and the data is reset.
 */
public final class BankServer {

    private static String url;
    private static Process process;

    private BankServer() {}

    public static synchronized String ensureRunning() {
        if (url != null) {
            return url;
        }
        BankClient.useBaseUrl(Config.API_URL);
        if (healthy()) {
            url = Config.API_URL;
            return url;
        }
        int port = freePort();
        String python = System.getenv().getOrDefault("PYTHON", "python3");
        ProcessBuilder pb = new ProcessBuilder(python, "-m", "uvicorn", "clearledger.api:app",
                "--host", "127.0.0.1", "--port", String.valueOf(port), "--log-level", "warning")
                .directory(Config.ROOT.toFile())
                .redirectErrorStream(true)
                .redirectOutput(Path.of(Config.logDir().toString(), "bank-test.log").toFile());
        try {
            process = pb.start();
        } catch (IOException e) {
            throw new IllegalStateException("Could not start the bank with " + python
                    + ". Run: python3 -m pip install -r bank-requirements.txt", e);
        }
        Runtime.getRuntime().addShutdownHook(new Thread(() -> process.destroy()));
        BankClient.useBaseUrl("http://127.0.0.1:" + port);
        Instant deadline = Instant.now().plus(Duration.ofSeconds(20));
        while (Instant.now().isBefore(deadline)) {
            if (healthy()) {
                url = BankClient.baseUrl();
                return url;
            }
            if (!process.isAlive()) {
                break;
            }
            sleep(200);
        }
        throw new IllegalStateException("Bank did not start. See " + Config.logDir().resolve("bank-test.log") + ". "
                + "Did you run: python3 -m pip install -r bank-requirements.txt ?");
    }

    /** Fresh seed data before a test. */
    public static void reset() {
        ensureRunning();
        BankClient.reset();
    }

    private static boolean healthy() {
        try {
            return "ok".equals(BankClient.health().get("status"));
        } catch (RuntimeException e) {
            return false;
        }
    }

    private static int freePort() {
        try (ServerSocket s = new ServerSocket(0)) {
            return s.getLocalPort();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
