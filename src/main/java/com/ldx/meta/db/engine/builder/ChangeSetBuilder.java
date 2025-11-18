package com.ldx.meta.db.engine.builder;

import com.ldx.meta.db.engine.configuration.MetaDbProperties;
import liquibase.change.Change;
import liquibase.changelog.ChangeSet;
import liquibase.changelog.DatabaseChangeLog;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * change set
 *
 * @author ludangxin
 * @since 2025/11/6
 */
@Setter
@Accessors(fluent = true)
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ChangeSetBuilder {
    private String id;

    private String comments;

    private String author;

    private boolean alwaysRun = false;

    private boolean runOnChange = false;

    private String filePath = "none";

    private String contextFilter;

    private String dbmsList;

    private DatabaseChangeLog changeLog;

    private final List<Change> changes = new ArrayList<>();

    private MetaDbProperties properties = MetaDbProperties.DEFAULT();

    public static ChangeSetBuilder getInstance() {
        return new ChangeSetBuilder();
    }

    public ChangeSetBuilder change(Change... change) {
        changes.addAll(new ArrayList<>(Arrays.asList(change)));

        return this;
    }

    public ChangeSet build() {
        if (changeLog == null) {
            changeLog = ChangeLogBuilder.getInstance()
                                        .build();
        }

        if (properties != null) {
            if (id == null || id.isEmpty()) {
                id = properties.getIdProvider()
                               .getNextId();
            }

            if (author == null || author.isEmpty()) {
                author = properties.getAuthor();
            }
        }

        changeLog.setLogicalFilePath(filePath);
        ChangeSet changeSet = new ChangeSet(id, author, alwaysRun, runOnChange, filePath, contextFilter, dbmsList, changeLog);
        changeSet.setComments(comments);
        changeSet.setLogicalFilePath(filePath);

        for (Change change : changes) {
            changeSet.addChange(change);
        }

        return changeSet;
    }
}
