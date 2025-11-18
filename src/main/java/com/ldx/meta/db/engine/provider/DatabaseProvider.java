package com.ldx.meta.db.engine.provider;

import com.ldx.meta.db.engine.builder.DatabaseBuilder;
import com.ldx.meta.db.engine.configuration.MetaDbProperties;
import liquibase.database.Database;

import java.sql.Connection;
import java.sql.SQLException;

public interface DatabaseProvider {
    Database build(Connection connection, MetaDbProperties metaDbProperties) throws SQLException;

    /**
     * 默认实现
     */
    static DatabaseProvider defaultProvider() {
        return DatabaseBuilder::build;
    }
}