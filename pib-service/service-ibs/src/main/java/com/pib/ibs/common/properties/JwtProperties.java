package com.pib.ibs.common.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "ibs.jwt")
public class JwtProperties {

    private String secret;
    private Integer expireMinutes;
    private Integer secondPerMinute;   
    private Integer millisPerSecond;

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public Integer getExpireMinutes() {
        return expireMinutes;
    }

    public void setExpireMinutes(Integer expireMinutes) {
        this.expireMinutes = expireMinutes;
    }

	public Integer getSecondPerMinute() {
		return secondPerMinute;
	}

	public void setSecondPerMinute(Integer secondPerMinute) {
		this.secondPerMinute = secondPerMinute;
	}

	public Integer getMillisPerSecond() {
		return millisPerSecond;
	}

	public void setMillisPerSecond(Integer millisPerSecond) {
		this.millisPerSecond = millisPerSecond;
	}
}