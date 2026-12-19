package dev.rehm.lingua.controller;

import dev.rehm.lingua.controller.dto.AgentChatRequest;
import dev.rehm.lingua.controller.dto.AgentChatResponse;
import dev.rehm.lingua.conversation.ConversationService;
import dev.rehm.lingua.core.AgentService;
import dev.rehm.lingua.core.execution.AgentExecutionResult;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/agent")
public class AgentController {

    private final AgentService agentService;
    private final ConversationService conversationService;


    public AgentController(AgentService agentService, ConversationService conversationService) {
        this.agentService = agentService;
        this.conversationService = conversationService;
    }

//    @PostMapping("/chat")
//    public ResponseEntity<AgentChatResponse> chat(@RequestBody @Valid AgentChatRequest request){
//        AgentExecutionResult answer = this.agentService.executeAgentLoop(request);
//
//        AgentChatResponse response = new AgentChatResponse(
//                request.conversationId(),
//                answer.response().message().content(),
//                answer.remainingToolCalls(),
//                answer.remainingIterations(),
//                answer.toolExecutionResults(),
//                answer.toolCalls(),
//                answer.successful(),
//                answer.failed(),
//                answer.agentTerminationReason(),
//                answer.agentResponseIssues(),
//                answer.response().doneReason(),
//                answer.response().evalCount(),
//                answer.response().promptEvalCount(),
//                answer.response().evalDuration()
//        );
//
//        return ResponseEntity.ok(response);
//    }

    @PostMapping("/conversations")
    public ResponseEntity<String> createConversation(){

        UUID conversationId = conversationService.openNewConversation();

        return ResponseEntity.ok(conversationId.toString());
    }
}