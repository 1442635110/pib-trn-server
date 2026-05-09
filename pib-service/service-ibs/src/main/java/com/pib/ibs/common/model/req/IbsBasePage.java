package com.pib.ibs.common.model.req;

import com.baomidou.mybatisplus.core.metadata.OrderItem;

import java.io.Serializable;
import java.util.List;

public class IbsBasePage implements Serializable {
    private Integer pageNum = 1;
    private Integer pageSize;

    private List<OrderItem> orderBy;

    public Integer getPageNum() {
        return pageNum;
    }

    public void setPageNum(Integer pageNum) {
        this.pageNum = pageNum;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    public List<OrderItem> getOrderBy() {
        return orderBy;
    }

    public void setOrderBy(List<OrderItem> orderBy) {
        this.orderBy = orderBy;
    }
}
