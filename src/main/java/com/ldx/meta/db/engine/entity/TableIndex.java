package com.ldx.meta.db.engine.entity;

import lombok.Builder;
import lombok.Data;
import org.apache.commons.lang3.ObjectUtils;

import java.util.List;

/**
 * 索引对象
 *
 * @author ludangxin
 * @since  2025/11/6
 */
@Data
@Builder
public class TableIndex {
    private String tableName;

    private String indexName;

    private Boolean unique;

    private List<String> columnNames;

    public boolean isUnique() {
        return ObjectUtils.isNotEmpty(unique) && unique;
    }
}
