package org.example.dbpool;

import org.example.log.ILogger;
import org.example.log.LogType;

public class ConnectionProxy implements IDatabaseConnection {

    private PhysicalDatabaseConnection realConnection;
    private final ConnectionPool pool;
    private final ILogger logger;

    public ConnectionProxy(PhysicalDatabaseConnection realConnection, ConnectionPool pool, ILogger logger) {
        this.realConnection = realConnection;
        this.pool = pool;
        this.logger = logger;
    }

    @Override
    public void executeQuery(String query) {
        if (realConnection == null) {
            throw new IllegalStateException("Connection is already closed.");
        }
        realConnection.executeQuery(query);
    }

    @Override
    public void close() {
        if (realConnection != null) {
            logger.log(LogType.SYSTEM, "Proxy intercepting close(). Returning " + realConnection.getConnectionId() + " to pool.");
            pool.releaseConnection(realConnection);
            realConnection = null;
        }
    }
}