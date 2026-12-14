package com.clearledger.labs.day5;

import com.anthropic.client.AnthropicClient;
import com.anthropic.core.http.StreamResponse;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.OutputConfig;
import com.anthropic.models.messages.batches.BatchCreateParams;
import com.anthropic.models.messages.batches.MessageBatch;
import com.anthropic.models.messages.batches.MessageBatchIndividualResponse;
import com.clearledger.fde.Config;
import com.clearledger.fde.Llm;
import com.clearledger.labs.day2.Common;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Lab 5.1 (optional): classify every ticket with the Message Batches API.
 *
 * <p>Batches cost about half as much and suit overnight backlogs. Results can take up to 24 hours, usually
 * far less.
 *
 * <pre>
 * ./lab run BatchDemo submit           (prints a batch id; costs API calls)
 * ./lab run BatchDemo results &lt;id&gt;
 * </pre>
 */
public final class BatchDemo {

    static final String SYSTEM = "Classify the bank dispute ticket. Reply with one code only: UNAUTH, DUPL, ATM_FAIL, "
            + "UPI_FAIL, NOT_RECV, AMT_ERR, LOST_STOLEN or OTHER.";

    private BatchDemo() {}

    /** One batch request per ticket, custom id = ticket id. Built offline, so you can inspect it first. */
    public static List<BatchCreateParams.Request> requests() {
        return Common.loadTickets().stream()
                .map(t -> BatchCreateParams.Request.builder()
                        .customId(t.ticketId())
                        .params(BatchCreateParams.Request.Params.builder()
                                .model(Config.MODEL)
                                .maxTokens(1024L)
                                .system(SYSTEM)
                                .outputConfig(Llm.effort(OutputConfig.Effort.LOW))
                                .addUserMessage(t.text())
                                .build())
                        .build())
                .toList();
    }

    static void submit() {
        MessageBatch batch = Llm.client().messages().batches()
                .create(BatchCreateParams.builder().requests(requests()).build());
        System.out.println("Batch id: " + batch.id() + " status: " + batch.processingStatus());
    }

    static void results(String batchId) {
        AnthropicClient client = Llm.client();
        MessageBatch batch = client.messages().batches().retrieve(batchId);
        System.out.println("status: " + batch.processingStatus() + " " + batch.requestCounts());
        if (!batch.processingStatus().equals(MessageBatch.ProcessingStatus.ENDED)) {
            return;
        }
        Map<String, String> labels = Common.loadTickets().stream()
                .collect(Collectors.toMap(Common.Ticket::ticketId, Common.Ticket::label));
        int right = 0;
        try (StreamResponse<MessageBatchIndividualResponse> stream = client.messages().batches().resultsStreaming(batchId)) {
            for (MessageBatchIndividualResponse r : stream.stream().toList()) {
                if (r.result().succeeded().isPresent()) {
                    Message m = r.result().succeeded().get().message();
                    String pred = Llm.textOf(m).strip();
                    right += pred.equals(labels.get(r.customId())) ? 1 : 0;
                    System.out.println(r.customId() + " " + labels.get(r.customId()) + " " + pred);
                }
            }
        }
        System.out.println("accuracy: " + (double) right / labels.size());
    }

    public static void main(String[] args) {
        if (args.length > 1 && args[0].equals("results")) {
            results(args[1]);
        } else {
            submit();
        }
    }
}
