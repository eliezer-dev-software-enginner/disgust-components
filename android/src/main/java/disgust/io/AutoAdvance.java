package disgust.io;

import java.util.Objects;
import java.util.function.Consumer;
import megalodonte.base.state.ReadableState;
import megalodonte.base.state.State;
import megalodonte.base.state.Subscription;

/**
 * View of a page index that moves it to the next page after some time, going back to the first page
 * after the last one. Any change of the index, automatic or not, restarts the time. As in
 * {@link AutoDismiss}, the timer belongs to each subscription, so it runs only while a screen shows
 * the component and is cancelled when the screen is left.
 */
final class AutoAdvance implements ReadableState<Integer> {
    private final State<Integer> index;
    private final int count;
    private final long intervalMillis;
    private final AutoDismiss.Timer timer;

    /**
     * Wraps an index.
     * @param index index to follow and to advance
     * @param count number of pages
     * @param intervalMillis time each page stays on screen
     * @param timer runs the change later
     */
    AutoAdvance(State<Integer> index, int count, long intervalMillis, AutoDismiss.Timer timer) {
        this.index = Objects.requireNonNull(index, "index");
        this.count = count;
        this.intervalMillis = intervalMillis;
        this.timer = timer;
    }

    /** {@inheritDoc} */
    @Override public Integer get() { return index.get(); }

    /** {@inheritDoc} */
    @Override public boolean isNull() { return index.isNull(); }

    /** {@inheritDoc} */
    @Override public void subscribe(Consumer<Integer> listener) { observe(listener); }

    /** Follows the index, scheduling the next page at every change; closing the subscription stops it. */
    @Override public Subscription observe(Consumer<Integer> listener) {
        Runnable[] cancel = { () -> { } };
        Subscription source = index.observe(value -> {
            cancel[0].run();
            cancel[0] = timer.schedule(
                    () -> index.set((Carousel.clamp(index.get(), count) + 1) % count), intervalMillis);
            listener.accept(value);
        });
        return Subscription.once(() -> {
            cancel[0].run();
            source.close();
        });
    }
}
