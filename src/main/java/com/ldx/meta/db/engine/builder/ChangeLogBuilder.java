package com.ldx.meta.db.engine.builder;

import liquibase.changelog.ChangeSet;
import liquibase.changelog.DatabaseChangeLog;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * change log
 *
 * @author ludangxin
 * @since  2025/11/6
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ChangeLogBuilder {

    public static ChangeLogBuilder getInstance() {
        return new ChangeLogBuilder();
    }

    private final List<ChangeSet> changeSets = new ArrayList<>();

    public ChangeLogBuilder changeSet(ChangeSet... changeSet) {
        changeSets.addAll(new ArrayList<>(Arrays.asList(changeSet)));

        return this;
    }

    public DatabaseChangeLog build() {
        DatabaseChangeLog changeLog = new DatabaseChangeLog();

        if (!changeSets.isEmpty()) {
            final ChangeSet anyChangeSet = changeSets.get(0);
            final String logicalFilePath = anyChangeSet.getLogicalFilePath();
            changeLog.setLogicalFilePath(logicalFilePath);
        }
        else {
            changeLog.setLogicalFilePath("default");
        }

        for (ChangeSet changeSet : changeSets) {
            changeLog.addChangeSet(changeSet);
        }

        return changeLog;
    }
}
