package com.pib.common.datasource.model;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 分页查询通用参数
 */
@Data
@NoArgsConstructor
public class SmsPageParams<T> {

    //当前页码默认值
    public static final long DEFAULT_PAGE_CURRENT = 1L;
    //每页记录数默认值
    public static final long DEFAULT_PAGE_SIZE = 10L;
    //当前页码
    private Long pageNo = DEFAULT_PAGE_CURRENT;
    //每页记录数默认值
    private Long pageSize = DEFAULT_PAGE_SIZE;

    //分页查询条件
    private T data;

    public SmsPageParams(long pageNo, long pageSize){
        this.pageNo = pageNo;
        this.pageSize = pageSize;
    }
}
