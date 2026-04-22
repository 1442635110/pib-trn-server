package com.pib.common.datasource.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 分页查询结果模型
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class SmsPageResult<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 660387410522009615L;

    //当前页码
    private long page;

    //每页记录数
    private long pageSize;

    //总记录数
    private long count;

    //数据列表
    private List<T> items;
}