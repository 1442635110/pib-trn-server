package com.pib.common.datasource.entity;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SmsDataScope {

    private String sqlFilter;

    @Override
    public String toString() {
        return this.sqlFilter;
    }
}
