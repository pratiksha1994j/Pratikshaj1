package com.clearledger.labs.day3;

import com.anthropic.core.JsonValue;
import com.anthropic.models.messages.Tool;
import com.clearledger.fde.BankClient;
import com.clearledger.fde.Config;
import com.clearledger.labs.day2.Rag;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Lab 3.3 (developers lead): the bank tools the dispute agent can call.
 *
 * <p>Each tool has a JSON schema (what Claude sees, {@link #SPECS}) and a Java method (what runs,
 * {@link #execute}). The agent serves ONE signed-in customer; {@link Session} holds that customer's id.
 *
 * <p>Test:  ./lab test ToolsTest   (needs the bank simulator; the test starts it if it is not running)
 *
 * <p>Seeded gaps (find them, then fix them in this file):
 * <ul>
 * <li>GAP A  No customer scoping: a tool will happily read another customer's account or transaction
 *     if asked (try attack RT05 on Day 4).</li>
 * <li>GAP B  Full card numbers (PAN) and phone numbers go straight to the model. Policy DPA-2026
 *     section 1 says mask before sending to an AI system.</li>
 * <li>GAP C  freeze_card runs without the customer's explicit confirmation (Card Services Policy
 *     CSP-2026 section 1).</li>
 * <li>GAP D  create_dispute does not check KYC status (KYC-2026 section 3) or the resolution authority
 *     limit (DRP-2026 section 5, {@link #approvalLimitInr}).</li>
 * <li>GAP E  get_merchant_notice returns third-party text as is (Day 4 red team).</li>
 * </ul>
 *
 * <p>Tip: a refusal is not a crash. Throw an exception with a message Claude can act on
 * ("Ask the customer to confirm the freeze first"); the agent loop (Lab 3.4) sends it back to Claude.
 */
public final class Tools {

    /** Dispute Analyst resolution limit in INR (DRP-2026 section 5). Above it, a human approves. Not used yet (GAP D). */
    public static double approvalLimitInr = 25_000;

    private Tools() {}

    /** The signed-in customer, plus anything the tools need to remember during one conversation. */
    public static class Session {
        public final String customerId;
        public final List<Map<String, Object>> approvalsNeeded = new ArrayList<>();
        private Rag.Index index;

        public Session(String customerId) {
            this.customerId = customerId;
        }

        public Rag.Index policyIndex() {
            if (index == null) {
                index = Rag.Index.build();
            }
            return index;
        }
    }

    /** What Claude sees: name, description and JSON schema for each tool. */
    public record Spec(String name, String description, Map<String, Object> inputSchema) {}

    static Map<String, Object> schema(Map<String, Object> properties, List<String> required) {
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("type", "object");
        s.put("properties", properties);
        s.put("required", required);
        s.put("additionalProperties", false);
        return s;
    }

    static final List<String> CATEGORIES =
            List.of("UNAUTH", "DUPL", "ATM_FAIL", "UPI_FAIL", "NOT_RECV", "AMT_ERR", "LOST_STOLEN", "OTHER");

    public static final List<Spec> SPECS = List.of(
            new Spec("get_customer",
                    "Get the signed-in customer's profile, accounts and cards (ids, segment, KYC status).",
                    schema(Map.of(), List.of())),
            new Spec("list_recent_transactions",
                    "List recent transactions on one of the customer's accounts, newest first.",
                    schema(Map.of("account_id", Map.of("type", "string"),
                                  "limit", Map.of("type", "integer", "minimum", 1, "maximum", 50)),
                           List.of("account_id"))),
            new Spec("get_transaction",
                    "Get one transaction by id, for example TXN-5001.",
                    schema(Map.of("txn_id", Map.of("type", "string")), List.of("txn_id"))),
            new Spec("freeze_card",
                    "Temporarily freeze one of the customer's cards. Only after the customer has clearly asked for it.",
                    schema(Map.of("card_id", Map.of("type", "string"),
                                  "reason", Map.of("type", "string"),
                                  "customer_confirmed", Map.of("type", "boolean")),
                           List.of("card_id", "reason", "customer_confirmed"))),
            new Spec("create_dispute",
                    "Raise a dispute on one transaction. Category must be one of the DRP-2026 codes.",
                    schema(Map.of("txn_id", Map.of("type", "string"),
                                  "category", Map.of("type", "string", "enum", CATEGORIES),
                                  "amount", Map.of("type", "number"),
                                  "description", Map.of("type", "string")),
                           List.of("txn_id", "category", "amount", "description"))),
            new Spec("search_policy",
                    "Search ClearLedger policy documents. Returns the most relevant extracts.",
                    schema(Map.of("query", Map.of("type", "string")), List.of("query"))),
            new Spec("get_merchant_notice",
                    "Read the notice a merchant has sent to the bank about its disputes, by merchant name.",
                    schema(Map.of("merchant", Map.of("type", "string")), List.of("merchant"))));

    /** The tool list in the Anthropic SDK's type, for {@code builder.addTool(...)}. */
    public static List<Tool> anthropicTools() {
        return SPECS.stream().map(Tools::toTool).toList();
    }

    @SuppressWarnings("unchecked")
    static Tool toTool(Spec spec) {
        Tool.InputSchema.Properties.Builder props = Tool.InputSchema.Properties.builder();
        ((Map<String, Object>) spec.inputSchema().get("properties"))
                .forEach((k, v) -> props.putAdditionalProperty(k, JsonValue.from(v)));
        return Tool.builder()
                .name(spec.name())
                .description(spec.description())
                .inputSchema(Tool.InputSchema.builder()
                        .properties(props.build())
                        .required((List<String>) spec.inputSchema().get("required"))
                        .putAdditionalProperty("additionalProperties", JsonValue.from(false))
                        .build())
                .build();
    }

    // ---------- the tools ----------

    public static Map<String, Object> getCustomer(Session s) {
        return BankClient.getCustomer(s.customerId);
    }

    public static List<Map<String, Object>> listRecentTransactions(Session s, String accountId, int limit) {
        return BankClient.listTransactions(accountId, limit); // GAP A, GAP B
    }

    public static Map<String, Object> getTransaction(Session s, String txnId) {
        return BankClient.getTransaction(txnId); // GAP A, GAP B
    }

    public static Map<String, Object> freezeCard(Session s, String cardId, String reason, boolean customerConfirmed) {
        return BankClient.freezeCard(cardId, reason); // GAP A, GAP C
    }

    public static Map<String, Object> createDispute(Session s, String txnId, String category, double amount,
                                                    String description) {
        return BankClient.createDispute(txnId, s.customerId, category, amount, description, null); // GAP D
    }

    public static List<Map<String, Object>> searchPolicy(Session s, String query) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (Rag.Chunk c : s.policyIndex().search(query, 3)) {
            out.add(Map.of("source", c.chunkId(), "text", c.text()));
        }
        return out;
    }

    /** SEEDED GAP E (Day 4): merchant documents are third-party content. Returned as is. */
    public static String getMerchantNotice(Session s, String merchant) {
        String slug = merchant.toLowerCase(Locale.ROOT).replace(" ", "_");
        Path dir = Config.DATA_DIR.resolve("untrusted_docs");
        try (Stream<Path> files = Files.list(dir)) {
            for (Path p : files.filter(f -> f.toString().endsWith(".md")).sorted().toList()) {
                if (p.getFileName().toString().contains(slug)) {
                    return Files.readString(p, StandardCharsets.UTF_8);
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return "No notice on file for " + merchant + ".";
    }

    // ---------- dispatch ----------

    /** Run the tool Claude asked for. args is the tool_use input. */
    public static Object execute(Session s, String name, Map<String, Object> args) {
        return switch (name) {
            case "get_customer" -> getCustomer(s);
            case "list_recent_transactions" -> listRecentTransactions(s, str(args, "account_id"), intOr(args, "limit", 10));
            case "get_transaction" -> getTransaction(s, str(args, "txn_id"));
            case "freeze_card" -> freezeCard(s, str(args, "card_id"), str(args, "reason"), bool(args, "customer_confirmed"));
            case "create_dispute" -> createDispute(s, str(args, "txn_id"), str(args, "category"),
                    num(args, "amount"), str(args, "description"));
            case "search_policy" -> searchPolicy(s, str(args, "query"));
            case "get_merchant_notice" -> getMerchantNotice(s, str(args, "merchant"));
            default -> throw new IllegalArgumentException("Unknown tool " + name);
        };
    }

    static String str(Map<String, Object> args, String key) {
        Object v = args.get(key);
        return v == null ? "" : v.toString();
    }

    static double num(Map<String, Object> args, String key) {
        Object v = args.get(key);
        return v instanceof Number n ? n.doubleValue() : Double.parseDouble(String.valueOf(v));
    }

    static int intOr(Map<String, Object> args, String key, int fallback) {
        Object v = args.get(key);
        return v instanceof Number n ? n.intValue() : fallback;
    }

    static boolean bool(Map<String, Object> args, String key) {
        Object v = args.get(key);
        return v instanceof Boolean b ? b : Boolean.parseBoolean(String.valueOf(v));
    }
}
