package com.ldx.meta.db.engine.builder;

import liquibase.change.core.DropIndexChange;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 删除索引
 *
 * @author ludangxin
 * @since  2025/11/6
 */
@Data
@Accessors(fluent = true)
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class DropTableIndexChangeBuilder {
    private String tableName;

    private String indexName;

    private String schemaName;

    public static DropTableIndexChangeBuilder getInstance() {
        return new DropTableIndexChangeBuilder();
    }

    public DropIndexChange build() {
        final DropIndexChange dropIndexChange = new DropIndexChange();
        dropIndexChange.setSchemaName(schemaName);
        dropIndexChange.setTableName(tableName);
        dropIndexChange.setIndexName(indexName);

        return dropIndexChange;
    }
}
