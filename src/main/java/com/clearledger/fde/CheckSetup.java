package com.clearledger.fde;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Checks the cloud lab without calling the Claude API. Run with: ./lab check
 * Add --live to also make one small Claude API call (Day 2 onwards).
 */
public final class CheckSetup {

    private record Row(String item, boolean ok, String detail) {}

    public static void main(String[] args) {
        boolean live = List.of(args).contains("--live");
        List<Row> rows = new ArrayList<>();

        int java = Runtime.version().feature();
        rows.add(new Row("Java 21 or newer", java >= 21, "Java " + Runtime.version()));

        boolean data = Files.isRegularFile(Config.DATA_DIR.resolve("bank").resolve("transactions.json"))
                && Files.isDirectory(Config.POLICY_DIR);
        rows.add(new Row("Lab data", data, Config.DATA_DIR.toString()));

        try {
            BankClient.health();
            rows.add(new Row("Bank simulator", true, BankClient.baseUrl()));
        } catch (RuntimeException e) {
            rows.add(new Row("Bank simulator", false, "not reachable: run ./bank start"));
        }

        String claude = run("claude", "--version");
        rows.add(new Row("Claude Code", claude != null, claude == null ? "not found: npm install -g @anthropic-ai/claude-code" : claude));

        String git = run("git", "--version");
        rows.add(new Row("Git", git != null, git == null ? "not found" : git));

        boolean key = !Config.get("ANTHROPIC_API_KEY", "").isBlank();
        rows.add(new Row("ANTHROPIC_API_KEY", key, key ? "set (Claude Code and the API labs use it)" : "not set: add the Codespaces secret, or sign in to Claude Code with /login"));

        if (live) {
            try {
                String reply = Llm.ask("Reply with the single word READY.");
                rows.add(new Row("Claude API call", reply.toUpperCase().contains("READY"), reply.strip()));
            } catch (RuntimeException e) {
                rows.add(new Row("Claude API call", false, e.getMessage()));
            }
        }

        System.out.println();
        for (Row r : rows) {
            System.out.printf("  %-4s %-30s %s%n", r.ok() ? "OK" : "--", r.item(), r.detail());
        }
        boolean required = rows.stream()
                .filter(r -> !r.item().startsWith("ANTHROPIC_API_KEY"))
                .allMatch(Row::ok);
        System.out.println();
        System.out.println(required ? "  Ready for the labs." : "  Something above needs fixing. Ask in the Zoom chat.");
        System.exit(required ? 0 : 1);
    }

    private static String run(String... cmd) {
        try {
            Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
            if (!p.waitFor(20, TimeUnit.SECONDS)) {
                p.destroyForcibly();
                return null;
            }
            try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
                String line = r.readLine();
                return p.exitValue() == 0 && line != null ? line.strip() : null;
            }
        } catch (Exception e) {
            return null;
        }
    }
}
