package dev.southside.server;

/** A rejection message safe to send to the native client. */
final class ProtocolException extends RuntimeException {
    ProtocolException(String message) { super(message); }
}
