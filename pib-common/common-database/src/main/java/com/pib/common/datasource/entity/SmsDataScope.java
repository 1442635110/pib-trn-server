package com.pib.common.datasource.entity;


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
