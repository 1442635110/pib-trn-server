package com.pib.common.datasource.service;

import com.pib.common.datasource.entity.SmsSysLogError;

public interface SmsSysLogErrorService extends SmsBaseService<SmsSysLogError>{

    boolean save(SmsSysLogError entity);
}
