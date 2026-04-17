package com.pib.common.datasource.entity;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class SmsDataScope {

    private String sqlFilter;

    @Override
    public String toString() {
        return this.sqlFilter;
    }

	public String getSqlFilter() {
		return sqlFilter;
	}

	public void setSqlFilter(String sqlFilter) {
		this.sqlFilter = sqlFilter;
	}
    
    
}
