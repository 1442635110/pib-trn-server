package com.pib.common.core.tl;

import java.util.HashMap;
import java.util.Map;

public class SmsVariableThreadLocal {

    private static final ThreadLocal<Map<String, Object>>  PRV_TL = new ThreadLocal<Map<String, Object>>(){
        @Override
        protected Map<String, Object> initialValue() {
            return new HashMap<String, Object>();
        }
    };

    public static Map<String,Object> get(){
        return PRV_TL.get();
    }

    public static void setAttribute(String ip_key,  Object ip_value){
        get().put(ip_key, ip_value);
    }

    public static <T>T getAttribute(String ip_key){
        return (T) get().get(ip_key);
    }

    public static <T>T getAttribute(Class<T> ip_key){
        return (T) get().get(ip_key);
    }

    public static void removeAttribute(String ip_key){
        get().remove(ip_key);
    }

    public static void clean(){
        get().clear();
    }

    public static void removeAll(){
        clean();
        PRV_TL.remove();
    }
}
