package com.pib.common.core.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

/**
 * 文件校验工具类
 *
 * @author sun peishuo
 * @version 1.0
 * @date 2025.06.09
 */
@Slf4j
public class SmsFileValidateUtils {


    // Excel .xls 文件头 magic number: D0 CF 11 E0 A1 B1 1A E1
    private static final byte[] XLS_HEADER = new byte[]{
            (byte) 0xD0, (byte) 0xCF, (byte) 0x11, (byte) 0xE0,
            (byte) 0xA1, (byte) 0xB1, (byte) 0x1A, (byte) 0xE1};

    // Excel .xlsx 文件头 magic number: 50 4B 03 04 0A 00 00 00
    private static final byte[] XLSX_HEADER_V1 = new byte[]{0x50, 0x4B, 0x03, 0x04, 0x0A, 0x00, 0x00, 0x00};

    // Excel .xlsx 文件头 magic number: 50 4B 03 04 10 00 06 00
    private static final byte[] XLSX_HEADER_V2 = new byte[]{0x50, 0x4B, 0x03, 0x04, 0x14, 0x00, 0x06, 0x00};


    /**
     * 判断文件是否是一个 excel 文件
     * @param file
     * @return
     * @throws IOException
     */
    public static boolean isExcelFile(MultipartFile file){
        if (file == null || file.isEmpty()) {
            return false;
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null){
            return false;
        }

        String fileName = originalFilename.toLowerCase();
        if (fileName.endsWith(".xls") || fileName.endsWith(".xlsx")) {
            try (InputStream inputStream = file.getInputStream()) {
                byte[] header = new byte[8];
                int bytesRead = inputStream.read(header);
                if (bytesRead == 8) {
                    if (fileName.endsWith(".xls")) {
                        return matchesHeader(header, XLS_HEADER);
                    } else if (fileName.endsWith(".xlsx")) {
                        return matchesHeader(header, XLSX_HEADER_V1)
                                || matchesHeader(header, XLSX_HEADER_V2);
                    }
                }
            }catch (IOException e){
                log.info("文件读取异常");
                return false;
            }
        }
        return false;
    }

    /**
     * 对比文件头
     * @param header 实际文件头
     * @param expectedHeader 期望文件头
     * @return 是否匹配
     */
    private static boolean matchesHeader(byte[] header, byte[] expectedHeader) {
        if (header == null || expectedHeader == null || header.length < expectedHeader.length) {
            return false;
        }
        for (int i = 0; i < expectedHeader.length; i++) {
            if (header[i] != expectedHeader[i]) {
                return false;
            }
        }
        return true;
    }
}
