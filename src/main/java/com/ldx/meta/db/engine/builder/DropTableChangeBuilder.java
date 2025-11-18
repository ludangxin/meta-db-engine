package com.ldx.meta.db.engine.builder;

import liquibase.change.core.DropTableChange;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * drop table
 *
 * @author ludangxin
 * @since  2025/11/6
 */
@Data
@Accessors(fluent = true)
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class DropTableChangeBuilder {
    private String schemaName;

    private String tableName;

    public static DropTableChangeBuilder getInstance() {
        return new DropTableChangeBuilder();
    }

    public DropTableChange build() {
        final DropTableChange dropTableChange = new DropTableChange();
        dropTableChange.setSchemaName(schemaName);
        dropTableChange.setTableName(tableName);

        return dropTableChange;
    }
}
