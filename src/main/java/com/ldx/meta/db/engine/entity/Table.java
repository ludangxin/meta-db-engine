package com.ldx.meta.db.engine.entity;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 表元信息管理
 *
 * @author ludangxin
 * @since  2025/11/6
 */
@Data
@Builder
public class Table {
    private String name;

    private String comment;

    private List<Column> columns;
}
