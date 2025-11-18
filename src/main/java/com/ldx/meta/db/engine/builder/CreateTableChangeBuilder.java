package com.ldx.meta.db.engine.builder;

import com.ldx.meta.db.engine.entity.Column;
import com.ldx.meta.db.engine.entity.Table;
import liquibase.change.ColumnConfig;
import liquibase.change.ConstraintsConfig;
import liquibase.change.core.CreateTableChange;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;

/**
 * 建表 change builder
 *
 * @author ludangxin
 * @since  2025/11/6
 */
@Data
@Accessors(fluent = true)
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CreateTableChangeBuilder {
    private String schemaName;

    private Table table;

    private boolean ifNotExists = true;

    public static CreateTableChangeBuilder getInstance() {
        return new CreateTableChangeBuilder();
    }

    public CreateTableChange build() {
        final String tableName = table.getName();
        final String tableComment = table.getComment();
        CreateTableChange createTableChange = new CreateTableChange();
        createTableChange.setSchemaName(schemaName);
        createTableChange.setTableName(tableName);
        createTableChange.setIfNotExists(ifNotExists);
        createTableChange.setRemarks(tableComment);
        final List<Column> columns = table.getColumns();

        if (CollectionUtils.isNotEmpty(columns)) {
            for (Column column : columns) {
                final ColumnConfig columnConfig = buildColumnConfig(column);
                createTableChange.addColumn(columnConfig);
            }
        }

        return createTableChange;
    }

    private static ColumnConfig buildColumnConfig(Column column) {
        ColumnConfig columnConfig = new ColumnConfig();
        columnConfig.setName(column.getName());
        columnConfig.setType(column.getType());
        columnConfig.setRemarks(column.getComment());
        columnConfig.setDefaultValue(column.getDefaultValue());
        final ConstraintsConfig constraintsConfig = new ConstraintsConfig();
        constraintsConfig.setNullable((!column.isNotNull()));
        constraintsConfig.setPrimaryKey(column.isPrimaryKey());
        columnConfig.setConstraints(constraintsConfig);
        return columnConfig;
    }
}
