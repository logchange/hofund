package dev.logchange.hofund.connection.spring.datasource;

import dev.logchange.hofund.connection.*;
import org.slf4j.Logger;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicReference;

import static dev.logchange.hofund.connection.HofundConnectionResult.NOT_APPLICABLE;
import static org.slf4j.LoggerFactory.getLogger;

public abstract class DatasourceConnection {

    private static final Logger log = getLogger(DatasourceConnection.class);

    private static final int QUERY_TIMEOUT = 1;
    private static final int CHECK_TIMEOUT = 2;
    protected final DataSource dataSource;
    protected final String testQuery;
    private FutureTask<HofundConnectionResult> runningCheck;
    private final AtomicReference<Connection> checkedConnection = new AtomicReference<>();

    public DatasourceConnection(DataSource dataSource, String testQuery) {
        this.dataSource = dataSource;
        this.testQuery = testQuery;
    }

    public HofundConnection toHofundConnection() {
        HofundConnection hofundConnection = new HofundConnection(
                getTarget(),
                getUrl(),
                Type.DATABASE,
                new AtomicReference<>(this::testConnectionWithinTimeout),
                getDbVendor());
        hofundConnection.setRequiredVersion(NOT_APPLICABLE);
        return hofundConnection;
    }

    protected abstract String getTarget();

    protected abstract String getUrl();

    protected abstract String getDbVendor();

    /**
     * Obtaining a connection has no time limit of its own: HikariCP waits 30 s by default, other pools may wait forever.
     * Waiting for it here would exceed Prometheus scrape_timeout and lose all metrics of the application.
     */
    private HofundConnectionResult testConnectionWithinTimeout() {
        try {
            return joinOrStartCheck().get(CHECK_TIMEOUT, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            log.warn("No response from database or no free connection in the pool within {} s, url: {}", CHECK_TIMEOUT, getUrl());
            abortCheckedConnection();
        } catch (ExecutionException e) {
            log.warn("Error testing database connection url: {} msg: {}", getUrl(), e.getCause().toString());
            log.debug("Exception: ", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return HofundConnectionResult.db(Status.DOWN);
    }

    /**
     * A check that exceeded the timeout is joined, not cancelled: a driver blocked on a socket ignores interruption,
     * so starting another one would take one more thread and connection with every scrape.
     */
    private synchronized FutureTask<HofundConnectionResult> joinOrStartCheck() {
        if (runningCheck == null || runningCheck.isDone()) {
            FutureTask<HofundConnectionResult> check = new FutureTask<>(this::testConnection);
            startDaemonThread(check);
            runningCheck = check;
        }
        return runningCheck;
    }

    private HofundConnectionResult testConnection() {
        log.debug("Testing db connection to: {} url: {}", getTarget(), getUrl());
        try (Connection connection = dataSource.getConnection()) {
            return executeTestQuery(connection);
        } catch (SQLException e) {
            log.warn("Error testing database connection url: {} msg: {}", getUrl(), e.toString());
            log.debug("Exception: ", e);
            return HofundConnectionResult.db(Status.DOWN);
        }
    }

    private HofundConnectionResult executeTestQuery(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(testQuery)) {
            // not earlier: aborting a lazy proxy that has no physical connection yet leaks one from the pool
            checkedConnection.set(connection);
            statement.setQueryTimeout(QUERY_TIMEOUT);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next() && Objects.equals(resultSet.getString(1), "1")) {
                return HofundConnectionResult.db(Status.UP);
            } else {
                log.warn("No connection to database url: {}", getUrl());
                return HofundConnectionResult.db(Status.DOWN);
            }
        } finally {
            checkedConnection.set(null);
        }
    }

    /**
     * The query timeout does not end a read from a connection that died silently, e.g. after a database failover.
     * Such a check would keep reporting DOWN although new connections already work.
     * The driver may block while aborting, so it is done once per check and never on the calling thread.
     */
    private void abortCheckedConnection() {
        Connection hangingConnection = checkedConnection.getAndSet(null);
        if (hangingConnection != null) {
            startDaemonThread(() -> {
                try {
                    hangingConnection.abort(Runnable::run);
                } catch (SQLException | RuntimeException | AbstractMethodError e) {
                    log.debug("Cannot abort connection to database url: {}", getUrl(), e);
                }
            });
        }
    }

    private static void startDaemonThread(Runnable task) {
        Thread thread = new Thread(task, "hofund-database-check");
        thread.setDaemon(true);
        thread.start();
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;

        DatasourceConnection that = (DatasourceConnection) o;
        return Objects.equals(getTarget(), that.getTarget())
                && Objects.equals(getUrl(), that.getUrl())
                && Objects.equals(getDbVendor(), that.getDbVendor());
    }

    @Override
    public int hashCode() {
        int result = Objects.hashCode(getTarget());
        result = 31 * result + Objects.hashCode(getUrl());
        result = 31 * result + Objects.hashCode(getDbVendor());
        return result;
    }
}
