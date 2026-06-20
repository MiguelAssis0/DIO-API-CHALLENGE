package dio.budgeting.application;

import dio.budgeting.domain.AuditSource;

import java.util.function.Supplier;

public final class AuditContext {
    private static final ThreadLocal<AuditSource> SOURCE = ThreadLocal.withInitial(() -> AuditSource.REST);

    private AuditContext() {
    }

    public static AuditSource currentSource() {
        return SOURCE.get();
    }

    public static void runAs(AuditSource source, Runnable action) {
        callAs(source, () -> {
            action.run();
            return null;
        });
    }

    public static <T> T callAs(AuditSource source, Supplier<T> action) {
        var previous = SOURCE.get();
        SOURCE.set(source);
        try {
            return action.get();
        } finally {
            SOURCE.set(previous);
        }
    }
}
