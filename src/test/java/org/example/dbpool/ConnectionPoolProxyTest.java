package org.example.dbpool;

import org.example.log.MockLogger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConnectionPoolProxyTest {

    private MockLogger spyLogger;
    private ConnectionPool pool;

    @BeforeEach
    void setUp() {
        spyLogger = MockLogger.get();
        spyLogger.clearLogs();
        pool = new ConnectionPool(2, spyLogger);
    }

    @Test
    void givenInitializedPool_whenAcquireConnection_thenPoolSizeDecreasesAndReturnsProxy() {
        assertEquals(2, pool.getAvailableCount());

        IDatabaseConnection connection = pool.acquireConnection();

        assertNotNull(connection);
        assertInstanceOf(ConnectionProxy.class, connection);
        assertEquals(1, pool.getAvailableCount());
        assertTrue(spyLogger.containsLog("Acquiring connection from pool: CONN-1"));
    }

    @Test
    void givenProxyConnection_whenCloseIsCalled_thenProxyInterceptsAndReturnsToPool() {
        IDatabaseConnection connection = pool.acquireConnection();
        assertEquals(1, pool.getAvailableCount());
        spyLogger.clearLogs();

        connection.close();

        assertEquals(2, pool.getAvailableCount());
        assertTrue(spyLogger.containsLog("Proxy intercepting close(). Returning CONN-1 to pool."));
        assertFalse(spyLogger.containsLog("Closing physical connection forever"));
    }

    @Test
    void givenClosedProxy_whenExecuteQueryIsCalled_thenThrowsIllegalStateException() {
        IDatabaseConnection connection = pool.acquireConnection();
        connection.close();

        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            connection.executeQuery("SELECT * FROM users");
        });

        assertEquals("Connection is already closed.", exception.getMessage());
    }

    @Test
    void givenExhaustedPool_whenAcquireConnection_thenThrowsRuntimeException() {
        pool.acquireConnection();
        pool.acquireConnection();

        assertEquals(0, pool.getAvailableCount());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            pool.acquireConnection();
        });

        assertEquals("Pool exhausted. Too many active clients.", exception.getMessage());
        assertTrue(spyLogger.containsLog("No available connections in the pool."));
    }

    @Test
    void givenPoolWithReusedConnection_whenExecuteQuery_thenPhysicalConnectionHandlesIt() {
        IDatabaseConnection conn1 = pool.acquireConnection();
        conn1.close();
        spyLogger.clearLogs();

        IDatabaseConnection conn2 = pool.acquireConnection();
        conn2.executeQuery("SELECT * FROM orders");

        assertTrue(spyLogger.containsLog("[CONN-2] Executing: SELECT * FROM orders"));
    }
}