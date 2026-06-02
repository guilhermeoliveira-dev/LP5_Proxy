package org.example.dbpool;

import org.example.log.ILogger;
import org.example.log.LogType;

public class PhysicalDatabaseConnection implements IDatabaseConnection {

    private final String connectionId;
    private final ILogger logger;

    public PhysicalDatabaseConnection(String connectionId, ILogger logger) {
        this.connectionId = connectionId;
        this.logger = logger;
        logger.log(LogType.SYSTEM, "Opening physical connection to database: " + connectionId);
    }

    @Override
    public void executeQuery(String query) {
        logger.log(LogType.SQL, "[" + connectionId + "] Executing: " + query);
    }

    @Override
    public void close() {
        logger.log(LogType.SYSTEM, "Closing physical connection forever: " + connectionId);
    }

    public String getConnectionId() {
        return connectionId;
    }
}