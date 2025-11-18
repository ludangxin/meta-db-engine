package com.ldx.meta.db.engine.builder;

import liquibase.change.core.AlterSequenceChange;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.math.BigInteger;

/**
 * 修改序列
 *
 * @author ludangxin
 * @since  2025/11/6
 */
@Data
@Accessors(fluent = true)
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class AlterSequenceChangeBuilder {
    private String schemaName;

    private String sequenceName;

    private long startValue = 1;

    public static AlterSequenceChangeBuilder getInstance() {
        return new AlterSequenceChangeBuilder();
    }

    public AlterSequenceChange build() {
        final AlterSequenceChange alterSequenceChange = new AlterSequenceChange();
        alterSequenceChange.setSchemaName(schemaName);
        alterSequenceChange.setSequenceName(sequenceName);
        alterSequenceChange.setIncrementBy(BigInteger.valueOf(startValue));

        return alterSequenceChange;
    }
}
