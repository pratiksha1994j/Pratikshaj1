package com.clearledger.labs.day2;

import com.anthropic.core.http.StreamResponse;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.OutputConfig;
import com.anthropic.models.messages.RawMessageStreamEvent;
import com.clearledger.fde.Config;
import com.clearledger.fde.Llm;

/**
 * Lab 2.1 (everyone): first calls to Claude from Java.
 *
 * <p>Run:  ./lab run Lab21FirstCalls
 *
 * <p>Read the output of each step and answer the questions in the participant handbook.
 */
public class Lab21FirstCalls {

    static void step1Hello() {
        System.out.println("\n--- Step 1: a single call ---");
        Message resp = Llm.create("lab2.1.hello", Llm.params()
                .addUserMessage("In two sentences, what does a bank dispute team do?"));
        System.out.println(Llm.textOf(resp));
        System.out.println("model: " + resp.model().asString() + " | stop_reason: "
                + resp.stopReason().map(r -> r.asString()).orElse("?"));
        System.out.println("usage: " + resp.usage().inputTokens() + " in / " + resp.usage().outputTokens() + " out");
    }

    static void step2SystemPrompt() {
        System.out.println("\n--- Step 2: same question, with a system prompt ---");
        String system = "You are the ClearLedger Bank dispute desk assistant. "
                + "Answer in plain English for a retail customer, at most 3 sentences. "
                + "Never promise a refund or a date that a policy does not state.";
        Message resp = Llm.create("lab2.1.system", Llm.params()
                .system(system)
                .addUserMessage("I was charged twice. Will I get my money back tomorrow?"));
        System.out.println(Llm.textOf(resp));
    }

    static void step3Effort() {
        System.out.println("\n--- Step 3: effort changes depth, latency and cost ---");
        String question = "A customer says an ATM did not give cash but the account was debited. "
                + "List the facts an analyst needs.";
        for (OutputConfig.Effort effort : new OutputConfig.Effort[] {OutputConfig.Effort.LOW, OutputConfig.Effort.HIGH}) {
            Message resp = Llm.create("lab2.1.effort." + effort, Llm.params()
                    .outputConfig(Llm.effort(effort))
                    .addUserMessage(question));
            String text = Llm.textOf(resp);
            System.out.println("[" + effort + "] output tokens: " + resp.usage().outputTokens());
            System.out.println(text.substring(0, Math.min(400, text.length())) + " ...\n");
        }
    }

    static void step4MultiTurn() {
        System.out.println("\n--- Step 4: the API is stateless, you send the history ---");
        MessageCreateParams.Builder history = Llm.params()
                .addUserMessage("My name is Priya and my card ends 4657.");
        Message first = Llm.create("lab2.1.turn1", history);
        history.addMessage(first); // the assistant's reply goes back into the history
        history.addUserMessage("What did I say my card ends with?");
        Message second = Llm.create("lab2.1.turn2", history);
        System.out.println(Llm.textOf(second));
    }

    static void step5Streaming() {
        System.out.println("\n--- Step 5: streaming ---");
        MessageCreateParams params = MessageCreateParams.builder()
                .model(Config.MODEL)
                .maxTokens(1024L)
                .addUserMessage("Write a 5-line checklist for handling a card dispute call.")
                .build();
        try (StreamResponse<RawMessageStreamEvent> stream = Llm.client().messages().createStreaming(params)) {
            stream.stream()
                    .flatMap(event -> event.contentBlockDelta().stream())
                    .flatMap(delta -> delta.delta().text().stream())
                    .forEach(t -> {
                        System.out.print(t.text());
                        System.out.flush();
                    });
        }
        System.out.println();
    }

    public static void main(String[] args) {
        System.out.println("Model: " + Config.MODEL + " | refusal fallback on: " + Config.FALLBACKS);
        step1Hello();
        step2SystemPrompt();
        step3Effort();
        step4MultiTurn();
        step5Streaming();
        System.out.println("\nCost log written to logs/usage.jsonl");
    }
}
