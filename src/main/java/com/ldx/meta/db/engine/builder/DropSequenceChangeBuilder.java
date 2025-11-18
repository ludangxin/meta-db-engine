package com.ldx.meta.db.engine.builder;

import liquibase.change.core.DropSequenceChange;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * drop sequence
 *
 * @author ludangxin
 * @since  2025/11/6
 */
@Data
@Accessors(fluent = true)
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class DropSequenceChangeBuilder {
    private String schemaName;

    private String sequenceName;

    public static DropSequenceChangeBuilder getInstance() {
        return new DropSequenceChangeBuilder();
    }

    public DropSequenceChange build() {
        final DropSequenceChange dropSequenceChange = new DropSequenceChange();
        dropSequenceChange.setSchemaName(schemaName);
        dropSequenceChange.setSequenceName(sequenceName);

        return dropSequenceChange;
    }
}
