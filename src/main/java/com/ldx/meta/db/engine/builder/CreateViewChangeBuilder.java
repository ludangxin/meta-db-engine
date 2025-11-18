package com.ldx.meta.db.engine.builder;

import liquibase.change.core.CreateViewChange;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * create view
 *
 * @author ludangxin
 * @since  2025/11/6
 */
@Data
@Accessors(fluent = true)
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CreateViewChangeBuilder {
    private String schemaName;

    private String viewName;

    private String sql;

    private boolean replaceIfExists = false;

     public static CreateViewChangeBuilder getInstance() {
        return new CreateViewChangeBuilder();
    }

    public CreateViewChange build() {
        final CreateViewChange createViewChange = new CreateViewChange();
        createViewChange.setSelectQuery(sql);
        createViewChange.setViewName(viewName);
        createViewChange.setSchemaName(schemaName);
        createViewChange.setReplaceIfExists(replaceIfExists);

        return createViewChange;
    }
}
