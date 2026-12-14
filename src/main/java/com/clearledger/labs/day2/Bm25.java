package com.clearledger.labs.day2;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A small BM25 keyword retriever, so the labs need no embedding service.
 *
 * <p>Most client banks will not let you send policy text to a third-party embedding API on
 * day one. Keyword retrieval plus a Claude rerank is a realistic start.
 *
 * <p>Nothing to change in this file. Read it so you know what "score" means in Lab 2.4.
 */
public final class Bm25 {

    static final Set<String> STOPWORDS = Set.of(("a an and are as at be by can do does for from has have how i if in is it its my "
            + "of on or the to was what when where which who why will with within").split(" "));

    private static final Pattern TOKEN = Pattern.compile("[a-z0-9]+(?:[.,][0-9]+)*");

    private final double k1;
    private final double b;
    private final List<List<String>> docs = new ArrayList<>();
    private final List<Map<String, Integer>> tf = new ArrayList<>();
    private final Map<String, Double> idf = new HashMap<>();
    private final double avgdl;

    public Bm25(List<String> documents) {
        this(documents, 1.5, 0.75);
    }

    public Bm25(List<String> documents, double k1, double b) {
        this.k1 = k1;
        this.b = b;
        long total = 0;
        Map<String, Integer> df = new HashMap<>();
        for (String d : documents) {
            List<String> tokens = tokenize(d);
            docs.add(tokens);
            total += tokens.size();
            Map<String, Integer> counts = new HashMap<>();
            for (String t : tokens) {
                counts.merge(t, 1, Integer::sum);
            }
            tf.add(counts);
            for (String t : new HashSet<>(tokens)) {
                df.merge(t, 1, Integer::sum);
            }
        }
        int n = docs.size();
        this.avgdl = (double) total / Math.max(n, 1);
        df.forEach((t, f) -> idf.put(t, Math.log(1 + (n - f + 0.5) / (f + 0.5))));
    }

    /** Lower-case words and numbers ("1,50,000" becomes "150000", "1.5" stays), stopwords removed. */
    public static List<String> tokenize(String text) {
        List<String> out = new ArrayList<>();
        Matcher m = TOKEN.matcher(text.toLowerCase(Locale.ROOT));
        while (m.find()) {
            String t = m.group();
            if (!STOPWORDS.contains(t)) {
                out.add(t.replace(",", ""));
            }
        }
        return out;
    }

    /** One BM25 score per document, in the order the documents were given. */
    public double[] scores(String query) {
        List<String> q = tokenize(query);
        double[] out = new double[docs.size()];
        for (int i = 0; i < docs.size(); i++) {
            Map<String, Integer> counts = tf.get(i);
            int len = docs.get(i).size();
            double s = 0.0;
            for (String t : q) {
                Integer f = counts.get(t);
                if (f == null) {
                    continue;
                }
                s += idf.get(t) * f * (k1 + 1) / (f + k1 * (1 - b + b * len / avgdl));
            }
            out[i] = s;
        }
        return out;
    }
}
