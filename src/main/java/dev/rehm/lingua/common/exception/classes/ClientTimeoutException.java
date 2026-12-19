package dev.rehm.lingua.common.exception.classes;

public class ClientTimeoutException extends RuntimeException {
    private final String methodName;




     public ClientTimeoutException(String message, String methodName) {
        super(message);
         this.methodName = methodName;
     }
}
