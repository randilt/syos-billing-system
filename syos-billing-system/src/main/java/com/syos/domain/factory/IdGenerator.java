package com.syos.domain.factory;

public class IdGenerator {
    private static int billSerialNumber = 1;
    private static int batchIdCounter = 1;
    private static int userIdCounter = 1;

    public static synchronized int nextBillSerialNumber() {
        return billSerialNumber++;
    }

    public static synchronized String nextBatchId() {
        return "BATCH-" + String.format("%06d", batchIdCounter++);
    }

    public static synchronized String nextUserId() {
        return "USER-" + String.format("%06d", userIdCounter++);
    }

    public static void reset() {
        billSerialNumber = 1;
        batchIdCounter = 1;
        userIdCounter = 1;
    }
}
