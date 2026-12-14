package com.clearledger.labs.day2;

import com.anthropic.models.messages.Message;
import com.clearledger.fde.Config;
import com.clearledger.fde.Json;
import com.clearledger.fde.Llm;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Lab 2.4 (developers lead): policy assistant, retrieval augmented generation (RAG).
 *
 * <p>Run:  ./lab run Rag "How many days does a customer have to raise a card dispute?"
 *
 * <p>The starter retrieves and answers. It has known weaknesses for you to find and fix.
 * Change one thing at a time; your tester measures each change with Lab 2.5 (RetrievalMetrics).
 *
 * <ul>
 * <li>TODO 1  chunk(): fixed 400-character chunks cut sections in half and lose the heading.
 *     Chunk by section ("## " headings) and keep the policy title and section heading on every
 *     chunk, so answers can cite "[file, section N]". Use chunk ids like
 *     {@code 01_dispute_resolution_policy.md#s3}.</li>
 * <li>TODO 2  answer(): the prompt never says what to do when the policies do not contain the
 *     answer. Try "What is ClearLedger's home loan interest rate?". Make it say so instead of
 *     guessing, and return a structured answer: answerable flag, answer text, citations
 *     (structured outputs, see Lab 2.2).</li>
 * <li>TODO 3  Index.search(): add a hybrid signal (for example a boost when query words appear in
 *     the section heading) and measure the change with RetrievalMetrics. Keep a change only if
 *     the numbers move.</li>
 * <li>TODO 4  rerank(): ask Claude to pick the most relevant chunks out of the top 8.</li>
 * </ul>
 */
public class Rag {

    /** One retrievable piece of a policy. section is empty until you do TODO 1. */
    public record Chunk(String chunkId, String doc, String section, String text) {}

    /**
     * What answer() returns. The starter leaves answerable null and citations empty (TODO 2).
     * chunks lists the chunk ids the answer was built from.
     */
    public record Answer(Boolean answerable, String answer, List<String> citations, List<String> chunks) {}

    /** All policy files, by file name, in name order. */
    public static Map<String, String> loadPolicies() {
        Map<String, String> out = new TreeMap<>();
        try (Stream<Path> files = Files.list(Config.POLICY_DIR)) {
            for (Path p : files.filter(f -> f.toString().endsWith(".md")).toList()) {
                out.put(p.getFileName().toString(), Files.readString(p, StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + Config.POLICY_DIR, e);
        }
        return out;
    }

    /** SEEDED WEAKNESS (TODO 1): fixed-size chunks, no overlap, heading lost. */
    public static List<Chunk> chunk(String docName, String text) {
        return chunk(docName, text, 400);
    }

    public static List<Chunk> chunk(String docName, String text, int size) {
        List<Chunk> out = new ArrayList<>();
        for (int i = 0; i < text.length(); i += size) {
            out.add(new Chunk(docName + "#" + (i / size), docName, "", text.substring(i, Math.min(i + size, text.length()))));
        }
        return out;
    }

    /** A BM25 index over policy chunks. */
    public static class Index {
        private final List<Chunk> chunks;
        private final Bm25 bm25;

        public Index(List<Chunk> chunks) {
            this.chunks = List.copyOf(chunks);
            this.bm25 = new Bm25(chunks.stream().map(Chunk::text).toList());
        }

        /** Chunk every policy file and index the chunks. */
        public static Index build() {
            List<Chunk> all = new ArrayList<>();
            loadPolicies().forEach((name, text) -> all.addAll(chunk(name, text)));
            return new Index(all);
        }

        public List<Chunk> chunks() {
            return chunks;
        }

        /** The k best chunks for the query, best first. Chunks that score 0 are left out. */
        public List<Chunk> search(String query, int k) {
            double[] scores = bm25.scores(query);
            List<Integer> order = new ArrayList<>();
            for (int i = 0; i < chunks.size(); i++) {
                order.add(i);
            }
            order.sort(Comparator.comparingDouble((Integer i) -> scores[i]).reversed()); // stable: ties keep file order
            return order.stream().limit(k).filter(i -> scores[i] > 0).map(chunks::get).toList();
        }
    }

    /** TODO 4: ask Claude to pick the k most useful chunks. */
    public static List<Chunk> rerank(String query, List<Chunk> chunks, int k) {
        return chunks.subList(0, Math.min(k, chunks.size()));
    }

    static final String SYSTEM = "You answer questions about ClearLedger Bank policies.";

    public static Answer answer(String question) {
        return answer(question, Index.build(), 3);
    }

    public static Answer answer(String question, Index index, int k) {
        List<Chunk> hits = rerank(question, index.search(question, 8), k);
        String context = hits.stream()
                .map(c -> "[" + c.chunkId() + "]\n" + c.text())
                .collect(Collectors.joining("\n\n"));
        Message resp = Llm.create("lab2.answer", Llm.params()
                .system(SYSTEM)
                .addUserMessage("Context:\n" + context + "\n\nQuestion: " + question));
        // TODO 2: structured answer with an answerable flag and citations
        return new Answer(null, Llm.textOf(resp), List.of(), hits.stream().map(Chunk::chunkId).toList());
    }

    public static void main(String[] args) {
        String q = args.length > 0 ? String.join(" ", args)
                : "How many days does a customer have to raise a card dispute?";
        Answer result = answer(q);
        System.out.println(result.answer());
        System.out.println("\nRetrieved: " + result.chunks());
        if (result.answerable() != null) {
            System.out.println(Json.pretty(result));
        }
    }
}
