package com.ldx.meta.db.engine.configuration;

import com.ldx.meta.db.engine.exception.MetaDbDataSourceException;
import com.ldx.meta.db.engine.provider.DatabaseProvider;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import liquibase.database.Database;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Objects;

/**
 * 数据源管理
 *
 * @author ludangxin
 * @since 2025/11/6
 */
@Slf4j
@Getter
public class MetaDbDataSource {

    private final DataSource dataSource;

    private final DatabaseProvider databaseProvider;

    private final MetaDbProperties metaDbProperties;

    public MetaDbDataSource(DataSource dataSource) {
        this(dataSource, DatabaseProvider.defaultProvider(), MetaDbProperties.DEFAULT());
    }

    public MetaDbDataSource(DataSource dataSource, MetaDbProperties metaDbProperties) {
        this(dataSource, DatabaseProvider.defaultProvider(), metaDbProperties);
    }

    public MetaDbDataSource(DataSource dataSource, DatabaseProvider provider, MetaDbProperties metaDbProperties) {
        this.dataSource = Objects.requireNonNull(dataSource, "dataSource can not be null");
        this.databaseProvider = Objects.requireNonNull(provider, "databaseProvider can not be null");
        this.metaDbProperties = Objects.requireNonNull(metaDbProperties, "metaDbProperties can not be null");
    }

    public static MetaDbDataSource from(DataSource dataSource) {
        return from(dataSource, DatabaseProvider.defaultProvider());
    }

    public static MetaDbDataSource from(DataSource dataSource, DatabaseProvider provider) {
        return new MetaDbDataSource(dataSource, provider, MetaDbProperties.DEFAULT());
    }

    public static MetaDbDataSource from(DataSource dataSource, DatabaseProvider provider, MetaDbProperties metaDbProperties) {
        return new MetaDbDataSource(dataSource, provider, metaDbProperties);
    }

    /**
     * JDBC HikariDataSource
     */
    public static MetaDbDataSource fromJdbc(String url, String username, String password) {
        return fromJdbc(url, username, password, DatabaseProvider.defaultProvider(), MetaDbProperties.DEFAULT());
    }

    public static MetaDbDataSource fromJdbc(String url, String username, String password, DatabaseProvider provider, MetaDbProperties metaDbProperties) {
        Objects.requireNonNull(url, "jdbc url can not be null");
        Objects.requireNonNull(username, "jdbc username can not be null");
        Objects.requireNonNull(password, "jdbc password can not be null");
        // 使用 HikariCP 构建 DataSource
        try {
            HikariConfig cfg = new HikariConfig();
            cfg.setJdbcUrl(url);
            cfg.setUsername(username);
            cfg.setPassword(password);
            cfg.setMaximumPoolSize(10);
            cfg.setMinimumIdle(1);
            cfg.setConnectionTimeout(10000);
            cfg.setPoolName("meta-db-hikari-pool");
            HikariDataSource ds = new HikariDataSource(cfg);
            return new MetaDbDataSource(ds, provider, metaDbProperties);
        } catch (Exception e) {
            throw new MetaDbDataSourceException("create HikariDataSource failed" + e.getMessage(), e);
        }
    }

    /**
     * 打开一个新的 Liquibase Database 实例
     */
    public Database openDatabase() {
        try {
            Connection conn = dataSource.getConnection();
            if (conn == null) {
                throw new MetaDbDataSourceException("open dataSource connection failed");
            }
            Database db = databaseProvider.build(conn, metaDbProperties);
            log.debug("openDatabase -> 获取连接 url: {}", conn.getMetaData() != null ? conn.getMetaData().getURL() : "unknown");
            return db;
        } catch (SQLException e) {
            throw new MetaDbDataSourceException("open dataSource connection failed", e);
        }
    }

    /**
     * 直接获取 JDBC Connection
     */
    public Connection getConnection() {
        try {
            return dataSource.getConnection();
        } catch (SQLException e) {
            throw new MetaDbDataSourceException("get jdbc connection failed", e);
        }
    }
}
