package com.ldx.meta.db.engine;

import com.ldx.meta.db.engine.configuration.MetaDbDataSource;
import com.ldx.meta.db.engine.configuration.MetaDbProperties;
import com.ldx.meta.db.engine.exception.MetaDbDataSourceException;
import com.ldx.meta.db.engine.exception.MetaDbEngineException;
import com.ldx.meta.db.engine.builder.ChangeLogBuilder;
import com.ldx.meta.db.engine.builder.ChangeSetBuilder;
import com.ldx.meta.db.engine.builder.SqlBuilder;
import liquibase.Contexts;
import liquibase.LabelExpression;
import liquibase.Liquibase;
import liquibase.change.Change;
import liquibase.changelog.ChangeSet;
import liquibase.changelog.DatabaseChangeLog;
import liquibase.database.Database;
import liquibase.exception.DatabaseException;
import liquibase.exception.LiquibaseException;
import liquibase.resource.ClassLoaderResourceAccessor;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 适配器入口
 *
 * @author ludangxin
 * @since 2025/11/6
 */
@Slf4j
public class MetaDbEngineService {
    private final MetaDbDataSource dataSource;

    private final MetaDbProperties metaDbProperties;

    public MetaDbEngineService(MetaDbDataSource dataSource) {
        this.dataSource = Objects.requireNonNull(dataSource, "dataSource can not be null");
        this.metaDbProperties = MetaDbProperties.DEFAULT();
    }

    public MetaDbEngineService(MetaDbDataSource dataSource, MetaDbProperties metaDbProperties) {
        this.dataSource = Objects.requireNonNull(dataSource, "dataSource can not be null");
        this.metaDbProperties = Objects.requireNonNull(metaDbProperties, "metaDbProperties can not be null");
    }

    public void execute(Change... changes) {
        this.execute(false, changes);
    }

    public void execute(boolean printSql, Change... changes) {
        if (changes == null || changes.length == 0) {
            log.warn("execute called with no changes -> no-op");
            return;
        }

        final ChangeSet changeSet = ChangeSetBuilder.getInstance()
                                                    .properties(metaDbProperties)
                                                    .change(changes)
                                                    .build();
        this.execute(printSql, changeSet);
    }

    public void execute(ChangeSet... changeSets) {
        this.execute(false, changeSets);
    }

    public void execute(boolean printSql, ChangeSet... changeSets) {
        if (changeSets == null || changeSets.length == 0) {
            log.warn("execute called with no changeSets -> no-op");
            return;
        }

        final DatabaseChangeLog changeLog = ChangeLogBuilder.getInstance()
                                                            .changeSet(changeSets)
                                                            .build();
        this.execute(printSql, changeLog);
    }

    public void execute(DatabaseChangeLog changeLog) {
        this.execute(false, changeLog);
    }

    public void execute(boolean printSql, DatabaseChangeLog changeLog) {
        if (changeLog == null || CollectionUtils.isEmpty(changeLog.getChangeSets())) {
            log.warn("execute called with empty changeLog -> no-op");
            return;
        }

        this.executeChangeLog(changeLog, printSql);
    }

    public List<String> getSqlList(Change... changes) {
        if (changes == null || changes.length == 0) {
            return Collections.emptyList();
        }

        final ChangeSet changeSet = ChangeSetBuilder.getInstance()
                                                    .properties(metaDbProperties)
                                                    .change(changes)
                                                    .build();
        return this.getSqlList(changeSet);
    }

    public List<String> getSqlList(ChangeSet... changeSets) {
        if (changeSets == null || changeSets.length == 0) {
            return Collections.emptyList();
        }

        final DatabaseChangeLog changeLog = ChangeLogBuilder.getInstance()
                                                            .changeSet(changeSets)
                                                            .build();
        return this.getSqlList(changeLog);
    }

    public List<String> getSqlList(DatabaseChangeLog changeLog) {
        if (changeLog == null) {
            return Collections.emptyList();
        }

        return this.generateSqlList(changeLog);
    }

    public String getSql(Change... changes) {
        List<String> list = getSqlList(changes);
        return list.isEmpty() ? "" : String.join(";\n", list) + ";";
    }

    public String getSql(ChangeSet... changeSets) {
        List<String> list = getSqlList(changeSets);
        return list.isEmpty() ? "" : String.join(";\n", list) + ";";
    }

    public String getSql(DatabaseChangeLog changeLog) {
        List<String> list = getSqlList(changeLog);
        return list.isEmpty() ? "" : String.join(";\n", list) + ";";
    }

    private void executeChangeLog(DatabaseChangeLog changeLog, boolean printSql) {
        try (final Database database = dataSource.openDatabase()) {
            if (printSql) {
                this.printSql(database, changeLog);
            }
            String url = safeGetDbUrl(database);
            Liquibase liquibase = new Liquibase(changeLog, new ClassLoaderResourceAccessor(), database);
            liquibase.update(new Contexts(), new LabelExpression());
            int executed = changeLog.getChangeSets() == null ? 0 : changeLog.getChangeSets()
                                                                            .size();
            log.info("liquibase execute success, URL: {}, changeSets: {}", url, executed);
        }
        catch (LiquibaseException e) {
            throw new MetaDbEngineException("liquibase execute failed: " + e.getMessage(), e, safeGenerateAllSql(changeLog));
        }
        catch (RuntimeException e) {
            throw new MetaDbEngineException("meta-db-engine execute changelog failed: " + e.getMessage(), e, safeGenerateAllSql(changeLog));
        }
    }

    private void printSql(DatabaseChangeLog changeLog) {
        try (final Database database = dataSource.openDatabase()) {
            printSql(database, changeLog);
        }
        catch (DatabaseException e) {
            throw new MetaDbDataSourceException("print sql failed", e);
        }
    }

    public void printSql(Database database, DatabaseChangeLog changeLog) {
        final String dbUrl = safeGetDbUrl(database);
        generateSqlList(changeLog).forEach(sql -> log.info("execute sql url:{} statement: {}", dbUrl, sql));
    }

    private List<String> generateSqlList(DatabaseChangeLog changeLog) {
        try (final Database database = dataSource.openDatabase()) {
            if (changeLog == null || CollectionUtils.isEmpty(changeLog.getChangeSets())) {
                return Collections.emptyList();
            }
            return changeLog.getChangeSets()
                            .stream()
                            .filter(Objects::nonNull)
                            .map(ChangeSet::getChanges)
                            .filter(CollectionUtils::isNotEmpty)
                            .flatMap(Collection::stream)
                            .map(change -> SqlBuilder.getInstance()
                                                     .database(database)
                                                     .change(change)
                                                     .build())
                            .collect(Collectors.toList());
        }
        catch (Exception e) {
            throw new MetaDbEngineException("generate sql failed", e, null);
        }
    }

    private List<String> safeGenerateAllSql(DatabaseChangeLog changeLog) {
        try {
            return this.generateSqlList(changeLog);
        }
        catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private String safeGetDbUrl(Database db) {
        try {
            return db != null && db.getConnection() != null ? db.getConnection()
                                                                .getURL() : "unknown";
        }
        catch (Exception e) {
            return "unknown";
        }
    }

    public TransientEngine lambda() {
        return new TransientEngine(this);
    }

    @Setter
    @Accessors(fluent = true)
    public static final class TransientEngine {
        private final MetaDbEngineService engine;

        private boolean printSql = false;

        private DatabaseChangeLog changeLog = ChangeLogBuilder.getInstance()
                                                              .build();

        private TransientEngine(MetaDbEngineService service) {
            this.engine = service;
        }

        public TransientEngine change(Change... changes) {
            final ChangeSet changeSet = ChangeSetBuilder.getInstance()
                                                        .properties(engine.metaDbProperties)
                                                        .change(changes)
                                                        .build();
            return this.changeSet(changeSet);
        }

        public TransientEngine changeSet(ChangeSet... changeSets) {
            for (ChangeSet changeSet : changeSets) {
                changeLog.addChangeSet(changeSet);
            }

            return this;
        }

        public TransientEngine changeLog(DatabaseChangeLog changeLog) {
            Objects.requireNonNull(changeLog, "changeLog can not be null");
            this.changeLog = changeLog;
            return this;
        }

        public void execute() {
            engine.execute(printSql, changeLog);
        }

        public void printSql() {
            engine.printSql(changeLog);
        }

        public List<String> getSqlList() {
            return engine.getSqlList(changeLog);
        }
    }
}
