package com.clearledger.labs.day2;

import com.clearledger.fde.Config;
import com.clearledger.fde.Json;
import com.clearledger.labs.day2.Rag.Chunk;
import com.clearledger.labs.day2.Rag.Index;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lab 2.5 (testers lead): measure retrieval before tuning it. No API calls.
 *
 * <p>Run:  ./lab run RetrievalMetrics            (k = 3)
 *          ./lab run RetrievalMetrics --k 5
 *
 * <p>For each answerable golden question we check the top-k chunks:
 * <ul>
 * <li>hit@k: the expected policy file appears in the top k</li>
 * <li>fact_recall@k: share of the must_include facts found in the top-k text</li>
 * <li>precision@k: share of the top-k chunks that come from the expected file</li>
 * </ul>
 *
 * <ul>
 * <li>TODO 1  mrr(): mean reciprocal rank of the first chunk from the expected file.</li>
 * <li>TODO 2  List the questions that miss at k=3: doc not found, or facts missing (which ones).
 *     Is it chunking, wording, or the golden set?</li>
 * </ul>
 */
public class RetrievalMetrics {

    /** One row of data/golden/policy_qa_golden.jsonl. expectedDoc is null for unanswerable questions. */
    public record Golden(String qid, String question,
                         @JsonProperty("expected_doc") String expectedDoc,
                         @JsonProperty("must_include") List<String> mustInclude,
                         boolean answerable) {}

    public static List<Golden> loadGolden() {
        return Json.readJsonl(Config.DATA_DIR.resolve("golden").resolve("policy_qa_golden.jsonl"), Golden.class);
    }

    static double round3(double x) {
        return Math.round(x * 1000) / 1000.0;
    }

    public static Map<String, Object> evaluate(Index index, int k) {
        List<Golden> rows = loadGolden().stream().filter(Golden::answerable).toList();
        double hit = 0;
        double fact = 0;
        double prec = 0;
        List<Object> misses = new ArrayList<>();
        for (Golden g : rows) {
            List<Chunk> hits = index.search(g.question(), k);
            List<String> docs = hits.stream().map(Chunk::doc).toList();
            String text = String.join(" ", hits.stream().map(Chunk::text).toList()).toLowerCase();
            boolean h = docs.contains(g.expectedDoc());
            hit += h ? 1 : 0;
            long found = g.mustInclude().stream().filter(m -> text.contains(m.toLowerCase())).count();
            fact += g.mustInclude().isEmpty() ? 1 : (double) found / g.mustInclude().size();
            prec += (double) docs.stream().filter(d -> d.equals(g.expectedDoc())).count() / k;
            if (!h) {
                misses.add(g.qid());
            }
        }
        int n = rows.size();
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("k", k);
        out.put("questions", n);
        out.put("hit@k", round3(hit / n));
        out.put("fact_recall@k", round3(fact / n));
        out.put("precision@k", round3(prec / n));
        out.put("misses", misses);
        return out;
    }

    public static double mrr(Index index) {
        return mrr(index, 10);
    }

    public static double mrr(Index index, int k) {
        throw new UnsupportedOperationException("TODO 1");
    }

    public static void main(String[] args) {
        int k = 3;
        for (int i = 0; i < args.length - 1; i++) {
            if (args[i].equals("--k")) {
                k = Integer.parseInt(args[i + 1]);
            }
        }
        Index index = Index.build();
        System.out.println("Chunks in index: " + index.chunks().size());
        System.out.println(Json.pretty(evaluate(index, k)));
        try {
            System.out.println("MRR: " + mrr(index));
        } catch (UnsupportedOperationException e) {
            System.out.println("Not done yet: " + e.getMessage());
        }
    }
}
