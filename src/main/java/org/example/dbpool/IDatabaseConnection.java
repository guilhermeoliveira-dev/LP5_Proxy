package org.example.dbpool;

public interface IDatabaseConnection {
    void executeQuery(String query);
    void close();
}