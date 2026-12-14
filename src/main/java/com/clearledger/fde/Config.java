package com.clearledger.fde;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Lab configuration, read from environment variables or a .env file in the repo root.
 * An environment variable always wins over the same name in .env.
 */
public final class Config {

    /** Repo root. Labs are started from the repo root (./lab and mvn both do that). */
    public static final Path ROOT = findRoot();
    private static final Map<String, String> DOTENV = loadDotEnv(ROOT.resolve(".env"));

    public static final String MODEL = get("CLEARLEDGER_MODEL", "claude-opus-5-5");
    public static final String JUDGE_MODEL = get("CLEARLEDGER_JUDGE_MODEL", MODEL);
    public static final String API_URL = get("CLEARLEDGER_API_URL", "http://127.0.0.1:8800");
    public static final boolean FALLBACKS = !"0".equals(get("FDE_FALLBACKS", "1"));
    /** logs/ by default. CLEARLEDGER_LOG_DIR moves it (mvn test sends offline test logs to target/test-logs). */
    public static final Path LOG_DIR = ROOT.resolve(get("CLEARLEDGER_LOG_DIR", "logs"));
    public static final Path RESULTS_DIR = ROOT.resolve("results");
    public static final Path DATA_DIR = ROOT.resolve("data");
    public static final Path POLICY_DIR = DATA_DIR.resolve("policies");

    private Config() {}

    /** Value from the environment, then .env, then the default. */
    public static String get(String name, String defaultValue) {
        String env = System.getenv(name);
        if (env != null && !env.isBlank()) {
            return env;
        }
        String fromFile = DOTENV.get(name);
        return fromFile != null && !fromFile.isBlank() ? fromFile : defaultValue;
    }

    /** Make sure logs/ exists and return it. */
    public static Path logDir() {
        try {
            Files.createDirectories(LOG_DIR);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create " + LOG_DIR, e);
        }
        return LOG_DIR;
    }

    private static Path findRoot() {
        String override = System.getenv("CLEARLEDGER_ROOT");
        if (override != null && !override.isBlank()) {
            return Path.of(override).toAbsolutePath();
        }
        Path dir = Path.of("").toAbsolutePath();
        for (Path p = dir; p != null; p = p.getParent()) {
            if (Files.exists(p.resolve("pom.xml")) && Files.isDirectory(p.resolve("data"))) {
                return p;
            }
        }
        return dir;
    }

    private static Map<String, String> loadDotEnv(Path file) {
        Map<String, String> out = new HashMap<>();
        if (!Files.exists(file)) {
            return out;
        }
        try {
            for (String raw : Files.readAllLines(file)) {
                String line = raw.strip();
                if (line.isEmpty() || line.startsWith("#") || !line.contains("=")) {
                    continue;
                }
                if (line.startsWith("export ")) {
                    line = line.substring(7).strip();
                }
                int eq = line.indexOf('=');
                String key = line.substring(0, eq).strip();
                String value = line.substring(eq + 1).strip();
                if (value.length() >= 2 && (value.startsWith("\"") && value.endsWith("\"")
                        || value.startsWith("'") && value.endsWith("'"))) {
                    value = value.substring(1, value.length() - 1);
                }
                out.put(key, value);
            }
        } catch (IOException e) {
            System.err.println("Could not read .env: " + e.getMessage());
        }
        return out;
    }
}
