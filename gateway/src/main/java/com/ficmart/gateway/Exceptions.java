package com.ficmart.gateway;

public class Exceptions {
            /** Permanent: bank said no (bad card, no funds). Never retry. */
    public static class BankRejectedException extends RuntimeException {
        public BankRejectedException(String msg) { super(msg); }
    }
    /** Bank kept failing. Outcome unknown, so reconciliation must resolve it. */
    public static class BankUnavailableException extends RuntimeException {
        public BankUnavailableException(String msg) { super(msg); }
    }
}
