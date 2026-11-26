package cn.iocoder.yudao.module.assistant.service.message;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * 算法 thinking/content 增量缓冲：攒成较长一段再落事件表 + 广播，限制最大等待，避免碎包与长间隔。
 * 结构事件、done、error 前必须 {@link #flush()}，保证与文本事件顺序一致。
 */
final class AssistantDeltaCoalescer {

    /** 攒够即发 */
    private static final int FLUSH_CHARS = 28;
    /** 首字入缓冲后最长等待 */
    private static final long MAX_WAIT_MS = 90L;

    private static final ScheduledExecutorService TIMER = Executors.newSingleThreadScheduledExecutor(runnable -> {
        Thread thread = new Thread(runnable, "assistant-delta-flush");
        thread.setDaemon(true);
        return thread;
    });

    private final Object lock = new Object();
    private final StringBuilder buffer = new StringBuilder();
    private final BiConsumer<String, String> sink;
    private final Consumer<Runnable> tenantRunner;
    private String pendingType;
    private ScheduledFuture<?> timer;

    AssistantDeltaCoalescer(BiConsumer<String, String> sink, Consumer<Runnable> tenantRunner) {
        this.sink = sink;
        this.tenantRunner = tenantRunner;
    }

    void add(String type, String delta) {
        synchronized (lock) {
            if (pendingType != null && !pendingType.equals(type)) {
                flushLocked();
            }
            pendingType = type;
            buffer.append(delta);
            if (buffer.length() >= FLUSH_CHARS) {
                flushLocked();
                return;
            }
            if (timer == null) {
                timer = TIMER.schedule(() -> tenantRunner.accept(this::flush), MAX_WAIT_MS, TimeUnit.MILLISECONDS);
            }
        }
    }

    void flush() {
        synchronized (lock) {
            flushLocked();
        }
    }

    private void flushLocked() {
        if (timer != null) {
            timer.cancel(false);
            timer = null;
        }
        if (buffer.length() == 0 || pendingType == null) {
            pendingType = null;
            return;
        }
        String type = pendingType;
        String text = buffer.toString();
        buffer.setLength(0);
        pendingType = null;
        sink.accept(type, text);
    }

}
