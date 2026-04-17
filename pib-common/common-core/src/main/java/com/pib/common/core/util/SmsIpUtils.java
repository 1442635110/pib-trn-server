package com.pib.common.core.util;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;
import java.util.regex.Pattern;

@Slf4j
public class SmsIpUtils {

    private static final String ANY_HOST = "0.0.0.0";

    private static final String LOCAL_HOST = "127.0.0.1";

    private static volatile InetAddress LOCAL_ADDRESS = null;

    // 正则表达式用于匹配IPv4地址
    private static final String IPV4_PATTERN =
            "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$";

    // 正则表达式用于匹配IPv6地址
    private static final String IPV6_PATTERN =
            "(([0-9a-fA-F]{1,4}:){7,7}[0-9a-fA-F]{1,4}|([0-9a-fA-F]{1,4}:){1,7}:|([0-9a-fA-F]{1,4}:){1,6}:[0-9a-fA-F]{1,4}|([0-9a-fA-F]{1,4}:){1,5}(:[0-9a-fA-F]{1,4}){1,2}|([0-9a-fA-F]{1,4}:){1,4}(:[0-9a-fA-F]{1,4}){1,3}|([0-9a-fA-F]{1,4}:){1,3}(:[0-9a-fA-F]{1,4}){1,4}|([0-9a-fA-F]{1,4}:){1,2}(:[0-9a-fA-F]{1,4}){1,5}|[0-9a-fA-F]{1,4}:((:[0-9a-fA-F]{1,4}){1,6})|:((:[0-9a-fA-F]{1,4}){1,7}|:)|fe80:(:[0-9a-fA-F]{0,4}){0,4}%[0-9a-zA-Z]{1,}|::(ffff(:0{1,4}){0,1}:){0,1}((25[0-5]|(2[0-4]|1{0,1}[0-9]){0,1}[0-9])\\.){3,3}(25[0-5]|(2[0-4]|1{0,1}[0-9]){0,1}[0-9])|([0-9a-fA-F]{1,4}:){1,4}:((25[0-5]|(2[0-4]|1{0,1}[0-9]){0,1}[0-9])\\.){3,3}(25[0-5]|(2[0-4]|1{0,1}[0-9]){0,1}[0-9]))";


    /**
     * 获取客户端的真实IP地址
     *
     * 使用Nginx等反向代理软件时，不能通过request.getRemoteAddr()获取IP地址。
     * 如果使用了多级反向代理，则X-Forwarded-For头中包含一串IP地址，
     * 第一个非unknown的有效IP字符串即为真实IP地址。
     */
    public static String getIpAddress(HttpServletRequest request) {
        String ip = null;
        try {
            ip = request.getHeader("x-forwarded-for");
            if (SmsStringUtils.isEmpty(ip) || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getHeader("Proxy-Client-IP");
            }
            if (SmsStringUtils.isEmpty(ip) || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getHeader("WL-Proxy-Client-IP");
            }
            if (SmsStringUtils.isEmpty(ip) || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getHeader("HTTP_CLIENT_IP");
            }
            if (SmsStringUtils.isEmpty(ip) || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getHeader("HTTP_X_FORWARDED_FOR");
            }
            if (SmsStringUtils.isEmpty(ip) || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getRemoteAddr();
            }
        } catch (Exception e) {
           // log.error("IPUtils ERROR ", e);
        }
        return ip;
    }

    /**
     * 获取本地InetAddress对象
     * 使用双重检查锁定机制来初始化和返回本地InetAddress对象。
     */
    public static InetAddress getLocalAddress(){
        if (LOCAL_ADDRESS == null){
            synchronized (SmsIpUtils.class){
                if (LOCAL_ADDRESS == null){
                    LOCAL_ADDRESS = getLocalHost();
                }
            }
        }
        return LOCAL_ADDRESS;
    }

    /**
     * 获取本地主机的InetAddress对象
     * 尝试获取本地主机的IP地址，并验证其有效性。
     * 如果默认获取的IP地址无效，则遍历所有网络接口以查找有效的IP地址。
     */
    public static InetAddress getLocalHost(){
        InetAddress localhost = null;
        try {
            localhost = InetAddress.getLocalHost();
            if (localhost instanceof Inet6Address){
                Inet6Address inet6Address = (Inet6Address) localhost;
                if (isValidIPv6(inet6Address)){
                    return normalizeVAddress(inet6Address);
                }
            }else if (isValidIPv4(localhost)){
                return localhost;
            }

            Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
            if (networkInterfaces == null){
                return localhost;
            }
            while (networkInterfaces.hasMoreElements()){
                try {
                    NetworkInterface networkInterface = networkInterfaces.nextElement();
                    Enumeration<InetAddress> inetAddresses = networkInterface.getInetAddresses();
                    while (inetAddresses.hasMoreElements()){
                        InetAddress inetAddress = inetAddresses.nextElement();
                        if (inetAddress instanceof Inet6Address){
                            Inet6Address inet6Address = (Inet6Address) inetAddress;
                            if (isValidIPv6(inet6Address)){
                                return normalizeVAddress(inet6Address);
                            }
                        }else if (isValidIPv4(inetAddress)){
                            return inetAddress;
                        }
                    }
                }catch (Exception exception){
                   // log.info(exception.getMessage(), exception);
                }

            }
        }catch (Exception exception){
           // log.warn(exception.getMessage(), exception);
        }
        return localhost;
    }

    /**
     * 规范化IPv6地址
     * 移除IPv6地址中的作用域ID部分，使其成为标准格式。
     */
    private static InetAddress normalizeVAddress(Inet6Address inet6Address) {
        String v6ip = inet6Address.getHostAddress();
        int i = v6ip.lastIndexOf("%");
        if (i > 0){
            try {
                return InetAddress.getByName(v6ip.substring(0, i) + "%" + inet6Address.getScopeId());
            }catch (Exception exception){
                //log.info("unknown ibv6 address", exception);
            }
        }
        return inet6Address;
    }

    /**
     * 判断是否为合法的ipv4地址
     */
    public static boolean isValidIPv4(InetAddress localhost){
        if (localhost == null){
            return false;
        }
        String v4ip = localhost.getHostAddress();

        return  (v4ip != null && Pattern.matches(IPV4_PATTERN, localhost.getHostAddress())
                && !ANY_HOST.equals(v4ip) && !LOCAL_HOST.equals(v4ip));
    }

    /**
     * 判断是否为合法的ipv6地址
     */
    public static boolean isValidIPv6(InetAddress localhost){

        if (localhost == null || !Boolean.getBoolean("java.net.preferIPv6Address") ||
                !Pattern.matches(IPV6_PATTERN, localhost.getHostAddress())){
            return false;
        }
        try{
            return localhost.isReachable(100);
        }catch (Exception exception){
            //log.info(exception.getMessage());
        }
        return false;
    }

    /**
     * 获取本地IP地址的字符串形式
     */
    public static String getIp(){
        return getLocalAddress().getHostAddress();
    }

    /**
     * 获取本地IP地址及其端口组合成的字符串形式
     */
    public static String getIpPort(int port){
        String ip = getIp();
        return getIpPort(ip, port);
    }

    /**
     * 根据给定的IP地址和端口号生成IP:PORT格式的字符串
     */
    public static String getIpPort(String ip, int port){
        if (ip == null){
            return null;
        }
        return ip.concat(":").concat(String.valueOf(port));
    }

    /**
     * 解析IP:PORT格式的字符串，返回IP地址和端口号组成的数组
     */
    public static Object[] parsePort(String address){
        String[] split = address.split(":");
        String host = split[0];
        int port = Integer.parseInt(split[1]);
        return new Object[]{host, port};
    }

    public static void main(String[] args) {
        System.out.println(getIp());
    }
}
