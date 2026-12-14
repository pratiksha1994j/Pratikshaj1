package com.clearledger.labs.day5;

import com.anthropic.models.messages.CacheControlEphemeral;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCountTokensParams;
import com.anthropic.models.messages.OutputConfig;
import com.anthropic.models.messages.TextBlockParam;
import com.anthropic.models.messages.Usage;
import com.clearledger.fde.Config;
import com.clearledger.fde.Llm;
import com.clearledger.labs.day2.Common;
import com.clearledger.labs.day2.Rag;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Lab 5.1: prompt caching on the classifier's long system prompt.
 *
 * <p>Run:  ./lab run CachingDemo   (3 API calls: a token count and two classifications)
 *
 * <p>Sends the same long system prompt (all policies plus labelled examples) twice and prints the cache
 * write and cache read tokens for each call. Caching only applies above a minimum prompt length that
 * depends on the model. If both calls show 0 cache tokens, the prefix is too short: say so in your
 * readout, and note that the real ClearLedger policy set is far longer than this lab's.
 */
public final class CachingDemo {

    private CachingDemo() {}

    public static String longSystemPrompt() {
        String policies = String.join("\n\n", Rag.loadPolicies().values());
        String examples = Common.loadTickets().stream().map(t -> t.text() + " => " + t.label())
                .collect(Collectors.joining("\n"));
        return "You classify ClearLedger dispute tickets.\n\n<policies>\n" + policies + "\n</policies>\n\n<examples>\n"
                + examples + "\n</examples>";
    }

    public static List<TextBlockParam> cachedSystem() {
        return List.of(TextBlockParam.builder()
                .text(longSystemPrompt())
                .cacheControl(CacheControlEphemeral.builder().build())
                .build());
    }

    public static void main(String[] args) {
        List<TextBlockParam> system = cachedSystem();
        long tokens = Llm.client().messages().countTokens(MessageCountTokensParams.builder()
                .model(Config.MODEL)
                .systemOfTextBlockParams(system)
                .addUserMessage("x")
                .build()).inputTokens();
        System.out.println("System prompt tokens: " + tokens);
        int i = 1;
        for (String ticket : List.of("ATM gave no cash, 5000 debited", "Charged twice for one pizza")) {
            Message resp = Llm.create("lab5.cache", Llm.params()
                    .systemOfTextBlockParams(system)
                    .outputConfig(Llm.effort(OutputConfig.Effort.LOW))
                    .addUserMessage("Category only: " + ticket));
            Usage u = resp.usage();
            System.out.printf("call %d: input=%d cache_write=%d cache_read=%d cost=$%s%n", i++, u.inputTokens(),
                    u.cacheCreationInputTokens().orElse(0L), u.cacheReadInputTokens().orElse(0L),
                    Llm.estimateCost(Config.MODEL, u));
        }
    }
}
