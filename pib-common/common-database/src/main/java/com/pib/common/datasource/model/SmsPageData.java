package com.pib.common.datasource.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 分页工具类
 */
@Data
@Schema(title = "分页数据")
public class SmsPageData<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = -8343441917277950549L;

    @Schema(title = "总记录数")
    private int total;

    @Schema(title = "列表数据")
    private List<T> list;

    /**
     * 分页
     * @param list   列表数据
     * @param total  总记录数
     */
    public SmsPageData(List<T> list, long total) {
        this.list = list;
        this.total = (int)total;
    }
}