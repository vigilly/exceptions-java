package dev.vigilly;

import io.sentry.ITransportFactory;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Configuration for {@link Vigilly#init(VigillyOptions)}.
 *
 * <p>The only required value is the {@link #getDsn() DSN}, which has the form
 * {@code https://<publicKey>@vigilly.dev/<projectId>}.
 */
public final class VigillyOptions {

    private String dsn;
    private String environment;
    private String release;
    private boolean debug = false;
    private final Map<String, String> tags = new LinkedHashMap<>();

    /**
     * Advanced/testing hook: a transport factory to delegate the actual HTTP send to. When set,
     * Vigilly still rewrites the ingest URL to the Observe path before handing the request to this
     * factory. Package-private on purpose — it is not part of the public branded surface.
     */
    private ITransportFactory transportFactory;

    public VigillyOptions() {}

    public VigillyOptions(final String dsn) {
        this.dsn = dsn;
    }

    public String getDsn() {
        return dsn;
    }

    public VigillyOptions setDsn(final String dsn) {
        this.dsn = dsn;
        return this;
    }

    public String getEnvironment() {
        return environment;
    }

    public VigillyOptions setEnvironment(final String environment) {
        this.environment = environment;
        return this;
    }

    public String getRelease() {
        return release;
    }

    public VigillyOptions setRelease(final String release) {
        this.release = release;
        return this;
    }

    public boolean isDebug() {
        return debug;
    }

    public VigillyOptions setDebug(final boolean debug) {
        this.debug = debug;
        return this;
    }

    /** Tags set with {@link #setTag(String, String)}, in insertion order. */
    public Map<String, String> getTags() {
        return Collections.unmodifiableMap(tags);
    }

    /**
     * Adds a tag to every event this client sends, from any thread. Use the {@code service.name}
     * tag to route an app's exceptions to its own component in Vigilly.
     */
    public VigillyOptions setTag(final String key, final String value) {
        if (key == null || key.trim().isEmpty()) {
            throw new IllegalArgumentException("tag key is required");
        }
        tags.put(key, value);
        return this;
    }

    ITransportFactory getTransportFactory() {
        return transportFactory;
    }

    VigillyOptions setTransportFactory(final ITransportFactory transportFactory) {
        this.transportFactory = transportFactory;
        return this;
    }
}
