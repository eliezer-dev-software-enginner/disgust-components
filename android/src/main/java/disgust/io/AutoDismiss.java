package disgust.io;

import android.os.Handler;
import android.os.Looper;
import java.util.Objects;
import java.util.function.Consumer;
import megalodonte.base.state.ReadableState;
import megalodonte.base.state.State;
import megalodonte.base.state.Subscription;

/**
 * View of a visibility flag that sets it back to false some time after it becomes true. The timer
 * belongs to each subscription, so it runs only while a screen shows the component and is cancelled
 * when the screen is left.
 */
final class AutoDismiss implements ReadableState<Boolean> {
    /** Schedules a task and returns how to cancel it. */
    interface Timer {
        /**
         * Runs a task once, later.
         * @param task work to run
         * @param delayMillis time to wait
         * @return cancels the task; does nothing if it has already run
         */
        Runnable schedule(Runnable task, long delayMillis);
    }

    /** Timer that runs the tasks on the Android main thread, where screen states must change. */
    static final Timer MAIN_THREAD = (task, delayMillis) -> {
        var handler = new Handler(Looper.getMainLooper());
        handler.postDelayed(task, delayMillis);
        return () -> handler.removeCallbacks(task);
    };

    private final State<Boolean> open;
    private final long durationMillis;
    private final Timer timer;

    /**
     * Wraps a flag.
     * @param open flag to follow and to set to false
     * @param durationMillis time to keep it true
     * @param timer runs the change later
     */
    AutoDismiss(State<Boolean> open, long durationMillis, Timer timer) {
        this.open = Objects.requireNonNull(open, "open");
        this.durationMillis = durationMillis;
        this.timer = timer;
    }

    /** {@inheritDoc} */
    @Override public Boolean get() { return open.get(); }

    /** {@inheritDoc} */
    @Override public boolean isNull() { return open.isNull(); }

    /** {@inheritDoc} */
    @Override public void subscribe(Consumer<Boolean> listener) { observe(listener); }

    /** Follows the flag, starting the timer whenever it is true; closing the subscription stops it. */
    @Override public Subscription observe(Consumer<Boolean> listener) {
        Runnable[] cancel = { () -> { } };
        Subscription source = open.observe(value -> {
            cancel[0].run();
            cancel[0] = Boolean.TRUE.equals(value)
                    ? timer.schedule(() -> open.set(false), durationMillis) : () -> { };
            listener.accept(value);
        });
        return Subscription.once(() -> {
            cancel[0].run();
            source.close();
        });
    }
}
