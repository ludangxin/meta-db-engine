package com.ldx.meta.db.engine.builder;

import liquibase.change.core.DropViewChange;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * drop view
 *
 * @author ludangxin
 * @since  2025/11/6
 */
@Data
@Accessors(fluent = true)
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class DropViewChangeBuilder {
    private String schemaName;

    private String viewName;

    public static DropViewChangeBuilder getInstance() {
        return new DropViewChangeBuilder();
    }

    public DropViewChange build() {
        final DropViewChange dropViewChange = new DropViewChange();
        dropViewChange.setSchemaName(schemaName);
        dropViewChange.setIfExists(true);
        dropViewChange.setViewName(viewName);

        return dropViewChange;
    }
}
