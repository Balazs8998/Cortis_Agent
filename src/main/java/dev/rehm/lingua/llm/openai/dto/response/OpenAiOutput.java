package dev.rehm.lingua.llm.openai.dto.response;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import dev.rehm.lingua.llm.openai.dto.response.tool.OpenAiToolFunctionCall;
import dev.rehm.lingua.llm.openai.dto.response.tool.OpenAiToolReasoning;


@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include =  JsonTypeInfo.As.PROPERTY,
        property = "type",
        visible = true
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = OpenAiMessage.class, name = "message"),
        @JsonSubTypes.Type(value =  OpenAiToolReasoning.class, name = "reasoning"),
        @JsonSubTypes.Type(value = OpenAiToolFunctionCall.class, name = "function_call"),
})
public interface OpenAiOutput {

    String type();
    String id();

}
