package com.pib.common.core.web;

import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;

import java.io.*;
import java.nio.charset.StandardCharsets;

/**
 * @Description: 请求参数缓存
 * @Author: 孙培硕
 * @Date: 2026-03-12 16:05
 */
public class SmsCachedRequestWrapper extends HttpServletRequestWrapper {

    private final byte[] buffer;

    private final String characterEncoding;

    /**
     * 构造函数
     * @param request 请求对象
     * @throws IOException 读取请求体异常
     */
    public SmsCachedRequestWrapper(HttpServletRequest request) throws IOException {
        super(request);
        // 保存原始字符编码
        this.characterEncoding = request.getCharacterEncoding() != null
                ? request.getCharacterEncoding() : StandardCharsets.UTF_8.name();
        // 读取并缓存请求体内容
        StringBuilder stringBuilder = new StringBuilder();
        try (BufferedReader bufferedReader = new BufferedReader(
                new InputStreamReader(request.getInputStream(), StandardCharsets.UTF_8))) {
            char[] charBuffer = new char[1024];
            int bytesRead;
            while ((bytesRead = bufferedReader.read(charBuffer)) > 0) {
                stringBuilder.append(charBuffer, 0, bytesRead);
            }
        }
        buffer = stringBuilder.toString().getBytes(StandardCharsets.UTF_8);
    }

    /**
     * 获取请求体
     * @return 请求体
     * @throws IOException 读取请求体异常
     */
    @Override
    public ServletInputStream getInputStream() throws IOException {
        final ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(this.buffer);

        return new ServletInputStream() {
            private boolean finished = false;

            @Override
            public boolean isFinished() {
                return finished || byteArrayInputStream.available() == 0;
            }

            @Override
            public boolean isReady() {
                return true;
            }

            @Override
            public void setReadListener(ReadListener readListener) {
                // 不支持异步读取
                if (readListener != null) {
                    throw new UnsupportedOperationException("异步读取不被支持");
                }
            }

            @Override
            public int read() throws IOException {
                int data = byteArrayInputStream.read();
                if (data == -1) {
                    finished = true;
                }
                return data;
            }

            @Override
            public int available() throws IOException {
                return byteArrayInputStream.available();
            }
        };
    }

    /**
     * 获取请求体
     * @return 请求体
     * @throws IOException 读取请求体异常
     */
    @Override
    public BufferedReader getReader() throws IOException {
        return new BufferedReader(new InputStreamReader(getInputStream()));
    }

    /**
     * 获取字符编码
     * @return 字符编码
     */
    @Override
    public String getCharacterEncoding() {
        return characterEncoding != null ? characterEncoding : super.getCharacterEncoding();
    }

}