package com.ldx.meta.db.engine.builder;

import com.ldx.meta.db.engine.configuration.MetaDbProperties;
import liquibase.database.Database;
import liquibase.database.DatabaseFactory;
import liquibase.database.jvm.JdbcConnection;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.SneakyThrows;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DriverManager;

/**
 * database
 *
 * @author ludangxin
 * @since  2025/11/6
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class DatabaseBuilder {

    @SneakyThrows
    public static Database build(DataSource dataSource) {
        return build(dataSource, MetaDbProperties.DEFAULT());
    }

    @SneakyThrows
    public static Database build(DataSource dataSource, MetaDbProperties metaDbProperties) {
        final Connection connection = dataSource.getConnection();

        return build(connection, metaDbProperties);
    }

    @SneakyThrows
    public static Database build(String url, String username, String password) {
        return build(url, username, password, MetaDbProperties.DEFAULT());
    }

    @SneakyThrows
    public static Database build(String url, String username, String password, MetaDbProperties metaDbProperties) {
        Connection connection = DriverManager.getConnection(url, username, password);

        return build(connection, metaDbProperties);
    }

    @SneakyThrows
    public static Database build(Connection connection) {
        return build(connection, MetaDbProperties.DEFAULT());
    }

    @SneakyThrows
    public static Database build(Connection connection, MetaDbProperties metaDbProperties) {
        final Database database = DatabaseFactory.getInstance().findCorrectDatabaseImplementation(new JdbcConnection(connection));

        if (metaDbProperties != null) {
            database.setDefaultSchemaName(metaDbProperties.getDefaultSchemaName());
            database.setLiquibaseSchemaName(metaDbProperties.getDefaultSchemaName());
            database.setDatabaseChangeLogTableName(metaDbProperties.getDatabaseChangeLogTableName());
            database.setDatabaseChangeLogLockTableName(metaDbProperties.getDatabaseChangeLogLockTableName());
        }

        return database;
    }
}
