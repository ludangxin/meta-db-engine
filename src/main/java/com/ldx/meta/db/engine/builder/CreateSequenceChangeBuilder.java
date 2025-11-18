package com.ldx.meta.db.engine.builder;

import liquibase.change.core.CreateSequenceChange;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.math.BigInteger;

/**
 * create sequence
 *
 * @author ludangxin
 * @since  2025/11/6
 */
@Data
@Accessors(fluent = true)
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CreateSequenceChangeBuilder {
    private String schemaName;

    private String sequenceName;

    private long startValue = 1;

    public static CreateSequenceChangeBuilder getInstance() {
        return new CreateSequenceChangeBuilder();
    }

    public CreateSequenceChange build() {
        final CreateSequenceChange createSequenceChange = new CreateSequenceChange();
        createSequenceChange.setSchemaName(schemaName);
        createSequenceChange.setStartValue(BigInteger.valueOf(startValue));
        createSequenceChange.setSequenceName(sequenceName);

        return createSequenceChange;
    }
}
