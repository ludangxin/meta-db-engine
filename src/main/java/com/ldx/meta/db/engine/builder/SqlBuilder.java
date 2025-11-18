package com.ldx.meta.db.engine.builder;

import liquibase.change.Change;
import liquibase.change.core.RawSQLChange;
import liquibase.changelog.ChangeSet;
import liquibase.changelog.DatabaseChangeLog;
import liquibase.database.Database;
import liquibase.sql.Sql;
import liquibase.sqlgenerator.SqlGeneratorFactory;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.ObjectUtils;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * sql
 *
 * @author ludangxin
 * @since  2025/11/6
 */
@Data
@Accessors(fluent = true)
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class SqlBuilder {
    private DatabaseChangeLog changeLog;

    private Database database;

    public static SqlBuilder getInstance() {
        return new SqlBuilder();
    }

    public SqlBuilder change(Change... changes) {
        final ChangeSet changeSet = ChangeSetBuilder.getInstance().change(changes)
                                                          .build();
        return this.changeSet(changeSet);
    }

    public SqlBuilder changeSet(ChangeSet... changeSets) {
        if (changeLog == null) {
            changeLog = ChangeLogBuilder.getInstance()
                                        .changeSet(changeSets)
                                        .build();
        }
        else {
            for (ChangeSet changeSet : changeSets) {
                changeLog.addChangeSet(changeSet);
            }
        }

        return this;
    }

    public String build() {
        if (changeLog == null) {
            return null;
        }

        final List<ChangeSet> changeSets = changeLog.getChangeSets();
        final List<Change> changes = changeSets.stream()
                                               .map(ChangeSet::getChanges)
                                               .flatMap(Collection::stream)
                                               .collect(Collectors.toList());
        return this.processChanges2SqlStr(changes);
    }

    private String processChanges2SqlStr(List<Change> changes) {
        StringBuilder sb = new StringBuilder();

        changes.stream()
               .map(change -> change.generateStatements(database))
               .filter(ObjectUtils::isNotEmpty)
               .flatMap(Arrays::stream)
               .forEach(sqlStatement -> {
                   Sql[] generatedSql = SqlGeneratorFactory.getInstance()
                                                           .generateSql(sqlStatement, database);

                   if (generatedSql != null) {
                       for (Sql sql : generatedSql) {
                           sb.append(sql.toSql());
                           sb.append(sql.getEndDelimiter());
                           sb.append("\n");
                       }
                   }
               });

        return sb.toString();
    }

    public static RawSQLChange build(String... sqlArr) {
        final RawSQLChange rawSqlChange = new RawSQLChange();
        rawSqlChange.setEndDelimiter(";");
        final StringBuilder sb = new StringBuilder();

        for (String sql : sqlArr) {
            sb.append(sql);
            sb.append(rawSqlChange.getEndDelimiter());
            sb.append("\n");
        }

        rawSqlChange.setSql(sb.toString());
        rawSqlChange.setSplitStatements(true);

        return rawSqlChange;
    }
}
