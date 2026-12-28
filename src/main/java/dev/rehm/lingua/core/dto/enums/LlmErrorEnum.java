package dev.rehm.lingua.core.dto.enums;

public enum LlmErrorEnum {

    // TODO: Investigate Ollama error responses and HTTP status codes.
// Analyze static and dynamic error messages in the Ollama source code.
// Define a reliable mapping strategy to LlmErrorEnum using HTTP status
// codes and error message patterns.
// Handle unknown errors with a fallback and preserve original error messages.
// Consider compatibility across different Ollama versions.
// Add unit tests for the error mapping logic.

    // Request
    INVALID_REQUEST("The request is invalid."),
    INVALID_PROMPT("The provided prompt is invalid."),

    // Model
    MODEL_NOT_FOUND("The requested model could not be found."),
    MODEL_UNAVAILABLE("The requested model is currently unavailable."),
    MODEL_CAPABILITY_NOT_SUPPORTED("The model does not support the requested capability."),

    // Token limits
    CONTEXT_LENGTH_EXCEEDED("The model context length has been exceeded."),
    MAX_OUTPUT_TOKENS_EXCEEDED("The maximum output token limit has been reached."),

    // Access
    AUTHENTICATION_ERROR("Provider authentication failed."),
    PERMISSION_DENIED("Access to the requested resource was denied."),

    // Usage limits
    RATE_LIMIT_EXCEEDED("The provider rate limit has been exceeded."),
    QUOTA_EXCEEDED("The provider usage quota has been exceeded."),

    // Content policy
    CONTENT_POLICY_VIOLATION("The content violates the provider's content policy."),

    // Provider
    SERVER_ERROR("An internal provider error occurred."),
    SERVICE_UNAVAILABLE("The provider service is currently unavailable."),
    SERVER_OVERLOADED("The provider server is currently overloaded."),

    // Communication
    CONNECTION_ERROR("Could not establish a connection to the provider."),
    TIMEOUT("The provider did not respond within the expected time."),

    // Response
    INVALID_RESPONSE("The provider returned an invalid response."),

    // Fallback
    UNKNOWN_ERROR("An unknown error occurred.");

    private final String defaultMessage;

    LlmErrorEnum(String defaultMessage) {
        this.defaultMessage = defaultMessage;
    }

    public String defaultMessage() {
        return defaultMessage;
    }
}