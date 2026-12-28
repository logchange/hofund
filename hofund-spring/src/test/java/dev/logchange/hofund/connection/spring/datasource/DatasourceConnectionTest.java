package dev.logchange.hofund.connection.spring.datasource;

import dev.logchange.hofund.connection.ConnectionFunction;
import dev.logchange.hofund.connection.Status;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.after;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DatasourceConnectionTest {

    private static final Duration WELL_BELOW_SCRAPE_TIMEOUT = Duration.ofSeconds(5);

    @Mock
    private DataSource dataSource;

    @Mock
    private Connection connection;

    @Mock
    private PreparedStatement statement;

    @Mock
    private ResultSet resultSet;

    private final CountDownLatch databaseIsBack = new CountDownLatch(1);

    private ConnectionFunction check;

    @BeforeEach
    void setUp() throws SQLException {
        lenient().when(connection.prepareStatement(anyString())).thenReturn(statement);
        lenient().when(statement.executeQuery()).thenReturn(resultSet);
        lenient().when(resultSet.next()).thenReturn(true);
        lenient().when(resultSet.getString(1)).thenReturn("1");
        check = new UnknownDatasourceConnection(dataSource).toHofundConnection().getFun().get();
    }

    @AfterEach
    void tearDown() {
        databaseIsBack.countDown();
    }

    @Test
    void shouldReportDownBeforeScrapeTimesOutWhenPoolWaitsForUnreachableDatabase() throws SQLException {
        // given:
        givenDatabaseHangsUntilItIsBack();

        // when:
        Status status = assertTimeoutPreemptively(WELL_BELOW_SCRAPE_TIMEOUT, this::checkStatus);

        // then:
        assertThat(status).isEqualTo(Status.DOWN);
    }

    @Test
    void shouldJoinHangingCheckInsteadOfTakingAnotherConnection() throws SQLException {
        // given:
        givenDatabaseHangsUntilItIsBack();
        assertThat(assertTimeoutPreemptively(WELL_BELOW_SCRAPE_TIMEOUT, this::checkStatus)).isEqualTo(Status.DOWN);

        // when:
        CompletableFuture.delayedExecutor(200, TimeUnit.MILLISECONDS).execute(databaseIsBack::countDown);
        Status status = assertTimeoutPreemptively(WELL_BELOW_SCRAPE_TIMEOUT, this::checkStatus);

        // then:
        assertThat(status).isEqualTo(Status.UP);
        verify(dataSource, times(1)).getConnection();
        verify(connection).close();
    }

    @Test
    void shouldCheckDatabaseAgainAfterPreviousCheckFinished() throws SQLException {
        // given:
        when(dataSource.getConnection())
                .thenThrow(new SQLException("Connection refused"))
                .thenReturn(connection);

        // when:
        Status whenRefused = checkStatus();
        Status whenBack = checkStatus();

        // then:
        assertThat(whenRefused).isEqualTo(Status.DOWN);
        assertThat(whenBack).isEqualTo(Status.UP);
    }

    @Test
    void shouldReportUpAgainWhenPreviousCheckHangsOnDeadConnection() throws SQLException {
        // given:
        Connection deadConnection = givenConnectionWithSilentServer();
        when(dataSource.getConnection()).thenReturn(deadConnection).thenReturn(connection);
        assertThat(checkStatus()).isEqualTo(Status.DOWN);

        // when / then:
        assertTimeoutPreemptively(WELL_BELOW_SCRAPE_TIMEOUT, () -> {
            while (checkStatus() != Status.UP) {
                Thread.sleep(50);
            }
        });
        verify(deadConnection).close();
    }

    @Test
    void shouldNotWaitForDriverThatBlocksWhileAbortingDeadConnection() throws SQLException {
        // given:
        Connection deadConnection = givenConnectionWithSilentServer();
        doAnswer(invocation -> {
            databaseIsBack.await();
            return null;
        }).when(deadConnection).abort(any());
        when(dataSource.getConnection()).thenReturn(deadConnection);

        // when:
        Status first = assertTimeoutPreemptively(WELL_BELOW_SCRAPE_TIMEOUT, this::checkStatus);
        Status second = assertTimeoutPreemptively(WELL_BELOW_SCRAPE_TIMEOUT, this::checkStatus);

        // then:
        assertThat(first).isEqualTo(Status.DOWN);
        assertThat(second).isEqualTo(Status.DOWN);
        verify(deadConnection, after(200).times(1)).abort(any());
    }

    @Test
    void shouldNotAbortConnectionAlreadyReturnedToPool() throws SQLException {
        // given:
        when(dataSource.getConnection()).thenReturn(connection).thenAnswer(invocation -> {
            databaseIsBack.await();
            return connection;
        });
        assertThat(checkStatus()).isEqualTo(Status.UP);

        // when:
        Status status = assertTimeoutPreemptively(WELL_BELOW_SCRAPE_TIMEOUT, this::checkStatus);

        // then:
        assertThat(status).isEqualTo(Status.DOWN);
        verify(connection, after(200).never()).abort(any());
    }

    @Test
    void shouldNotAbortConnectionThatIsStillWaitingForPhysicalOne() throws SQLException {
        // given:
        Connection lazyConnection = mock(Connection.class);
        when(dataSource.getConnection()).thenReturn(lazyConnection);
        when(lazyConnection.prepareStatement(anyString())).thenAnswer(invocation -> {
            databaseIsBack.await();
            return statement;
        });

        // when:
        Status status = assertTimeoutPreemptively(WELL_BELOW_SCRAPE_TIMEOUT, this::checkStatus);

        // then:
        assertThat(status).isEqualTo(Status.DOWN);
        verify(lazyConnection, after(200).never()).abort(any());
    }

    @Test
    void shouldHandleDriverThatDoesNotSupportAbort() throws Exception {
        // given:
        AtomicReference<Throwable> uncaught = new AtomicReference<>();
        CompletableFuture<Thread> abortingThread = new CompletableFuture<>();
        Connection deadConnection = givenConnectionWithSilentServer();
        doAnswer(invocation -> {
            Thread.currentThread().setUncaughtExceptionHandler((thread, e) -> uncaught.set(e));
            abortingThread.complete(Thread.currentThread());
            throw new AbstractMethodError();
        }).when(deadConnection).abort(any());
        when(dataSource.getConnection()).thenReturn(deadConnection);

        // when:
        Status status = assertTimeoutPreemptively(WELL_BELOW_SCRAPE_TIMEOUT, this::checkStatus);

        // then:
        assertThat(status).isEqualTo(Status.DOWN);
        abortingThread.get(1, TimeUnit.SECONDS).join(1000);
        assertThat(uncaught).hasNullValue();
    }

    @Test
    void shouldReportDownWhenDatabaseReturnsUnexpectedResult() throws SQLException {
        // given:
        when(dataSource.getConnection()).thenReturn(connection);
        when(resultSet.getString(1)).thenReturn("0");

        // when:
        Status status = checkStatus();

        // then:
        assertThat(status).isEqualTo(Status.DOWN);
    }

    @Test
    void shouldReportDownAndKeepInterruptionWhenWaitingThreadIsInterrupted() throws SQLException {
        // given:
        Thread waitingThread = Thread.currentThread();
        when(dataSource.getConnection()).thenAnswer(invocation -> {
            waitingThread.interrupt();
            databaseIsBack.await();
            return connection;
        });

        // when:
        Status status = checkStatus();
        boolean interrupted = Thread.interrupted();

        // then:
        assertThat(status).isEqualTo(Status.DOWN);
        assertThat(interrupted).isTrue();
    }

    @Test
    void shouldReportDownWhenDriverThrowsRuntimeException() throws SQLException {
        // given:
        when(dataSource.getConnection()).thenThrow(new IllegalStateException("Pool is closed"));

        // when:
        Status status = checkStatus();

        // then:
        assertThat(status).isEqualTo(Status.DOWN);
    }

    private void givenDatabaseHangsUntilItIsBack() throws SQLException {
        when(dataSource.getConnection()).thenAnswer(invocation -> {
            databaseIsBack.await();
            return connection;
        });
    }

    private Connection givenConnectionWithSilentServer() throws SQLException {
        Connection deadConnection = mock(Connection.class);
        PreparedStatement hangingStatement = mock(PreparedStatement.class);
        CountDownLatch aborted = new CountDownLatch(1);
        when(deadConnection.prepareStatement(anyString())).thenReturn(hangingStatement);
        when(hangingStatement.executeQuery()).thenAnswer(invocation -> {
            aborted.await();
            throw new SQLException("Socket closed");
        });
        lenient().doAnswer(invocation -> {
            aborted.countDown();
            return null;
        }).when(deadConnection).abort(any());
        return deadConnection;
    }

    private Status checkStatus() {
        return check.getConnection().getStatus();
    }
}
