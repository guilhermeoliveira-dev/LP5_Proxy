package org.example.dbpool;

import org.example.log.ILogger;
import org.example.log.LogType;

import java.util.LinkedList;
import java.util.Queue;

public class ConnectionPool {

    private final Queue<PhysicalDatabaseConnection> availableConnections = new LinkedList<>();
    private final ILogger logger;

    public ConnectionPool(int initialSize, ILogger logger) {
        this.logger = logger;
        for (int i = 1; i <= initialSize; i++) {
            availableConnections.offer(new PhysicalDatabaseConnection("CONN-" + i, logger));
        }
        logger.log(LogType.SYSTEM, "Connection pool initialized with " + initialSize + " connections.");
    }

    public IDatabaseConnection acquireConnection() {
        PhysicalDatabaseConnection physical = availableConnections.poll();

        if (physical == null) {
            logger.log(LogType.ERROR, "No available connections in the pool.");
            throw new RuntimeException("Pool exhausted. Too many active clients.");
        }

        logger.log(LogType.SYSTEM, "Acquiring connection from pool: " + physical.getConnectionId());
        return new ConnectionProxy(physical, this, logger);
    }

    public void releaseConnection(PhysicalDatabaseConnection connection) {
        availableConnections.offer(connection);
        logger.log(LogType.SYSTEM, "Connection returned to pool: " + connection.getConnectionId());
    }

    public int getAvailableCount() {
        return availableConnections.size();
    }
}