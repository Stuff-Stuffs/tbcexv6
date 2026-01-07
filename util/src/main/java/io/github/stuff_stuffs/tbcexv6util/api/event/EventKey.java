package io.github.stuff_stuffs.tbcexv6util.api.event;

public abstract class EventKey<Event> {
    private final Class<Event> eventClass;

    protected EventKey(final Class<Event> eventClass) {
        this.eventClass = eventClass;
    }

    public Class<Event> eventClass() {
        return eventClass;
    }

    public abstract Event invoker(Event[] events);

    @Override
    public final boolean equals(final Object o) {
        if (!(o instanceof final EventKey<?> key)) {
            return false;
        }

        return eventClass.equals(key.eventClass);
    }

    @Override
    public int hashCode() {
        return eventClass.hashCode();
    }
}
