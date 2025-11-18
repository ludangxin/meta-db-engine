package com.ldx.meta.db.engine.builder;

import com.ldx.meta.db.engine.entity.TableIndex;
import liquibase.change.AddColumnConfig;
import liquibase.change.core.CreateIndexChange;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 创建索引
 *
 * @author ludangxin
 * @since  2025/11/6
 */
@Setter
@Accessors(fluent = true)
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CreateTableIndexChangeBuilder {
    private String schemaName;

    private TableIndex tableIndex;

    public static CreateTableIndexChangeBuilder getInstance() {
        return new CreateTableIndexChangeBuilder();
    }

    public CreateIndexChange build() {
        final String indexName = tableIndex.getIndexName();
        final String tableName = tableIndex.getTableName();
        final CreateIndexChange createIndexChange = new CreateIndexChange();
        createIndexChange.setSchemaName(schemaName);
        createIndexChange.setIndexName(indexName);
        createIndexChange.setTableName(tableName);
        createIndexChange.setUnique(tableIndex.isUnique());
        final List<String> columnNames = tableIndex.getColumnNames();

        for (String columnName : columnNames) {
            final AddColumnConfig addColumnConfig = new AddColumnConfig();
            addColumnConfig.setName(columnName);
            createIndexChange.addColumn(addColumnConfig);
        }

        return createIndexChange;
    }
}
