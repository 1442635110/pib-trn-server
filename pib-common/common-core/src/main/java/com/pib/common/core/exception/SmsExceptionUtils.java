package com.pib.common.core.exception;

import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.ClassUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import java.lang.reflect.InvocationTargetException;

public class SmsExceptionUtils {

	private static Logger log = LoggerFactory.getLogger(SmsExceptionUtils.class);

    public static Exception getException(Throwable exception) {
        return getException(exception, null);
    }

    public static Exception getException(Throwable exception, String ip_msg) {
        try {
            // 解包反射调用异常，获取原始目标异常
            if (exception instanceof InvocationTargetException) {
                exception = ((InvocationTargetException) exception).getTargetException();
            }

            // 获取当前调用位置的堆栈信息，包括方法名、类名和行号
            StackTraceElement stackTraceElement = getStackTrace(new Exception().getStackTrace());
            String methodName = stackTraceElement.getMethodName();
            String className = stackTraceElement.getClassName();
            int lineNumber = stackTraceElement.getLineNumber();
            StackTraceElement[] traces = exception.getStackTrace();

            if (traces != null) {
                int tmpLine = -1;
                for (int loc_i = 0; loc_i < traces.length; loc_i++) {
                    if (traces[loc_i].getClassName().equals(className)
                            && traces[loc_i].getMethodName().equals(methodName)
                            && traces[loc_i].getLineNumber() < lineNumber
                            && traces[loc_i].getLineNumber() > tmpLine) {
                        tmpLine = traces[loc_i].getLineNumber();
                        break;
                    }
                }

                if (tmpLine != -1) {
                    lineNumber = tmpLine;
                }
            }
            className = ClassUtils.getShortClassName(className);
            String methodDesc = methodName + "(line:" + lineNumber + (ip_msg == null ? "" : ";" + ip_msg) + ")";
            //如果异常属于本系统的异常
            if (exception instanceof SmsException) {
                String txPath = className + "." + methodDesc;
                SmsException smsException = (SmsException) exception;
                if (!txPath.equals(smsException.getTxPath())) {
                    smsException.setTxPath("<-" + txPath);
                }
                return (Exception) exception;
            } else {
                try {
                    //打印异常完整调用链
                    if (log.isDebugEnabled()){
                        ExceptionUtils.printRootCauseStackTrace(exception);
                    }
                } catch (Throwable throwable) {
                    log.warn("print stacktrace failed:" + throwable);
                }

                StackTraceElement[] stackTraceElements = null;
                if (exception instanceof NullPointerException) {
                    stackTraceElements = exception.getStackTrace();
                }
                SmsSystemException smsSystemException = new SmsSystemException(exception);
                smsSystemException.initTxPath();

                if (stackTraceElements != null) {
                    if (ArrayUtils.isNotEmpty(stackTraceElements)) {
                        for (int i = 0; i < stackTraceElements.length - 1; i++) {
                            StackTraceElement ste = stackTraceElements[i];
                            String steMethodName = ste.getMethodName();
                            String steClassName = ste.getClassName();
                            int steLineNumber = ste.getLineNumber();
                            String steShortClassName = ClassUtils.getShortClassName(steClassName);
                            String steMethodDesc = steMethodName + "(line:)" + steLineNumber + ")";
                            if (i == 0) {
                                smsSystemException.setTxPath(steShortClassName + "." + steMethodDesc);
                            } else {
                                smsSystemException.setTxPath("<-" + steShortClassName + "." + steMethodDesc);
                            }
                        }
                    }
                    smsSystemException.setTxPath("<-" + className + "." + methodDesc);
                } else {
                    smsSystemException.setTxPath(className + "." + methodDesc);
                }
                return smsSystemException;
            }
        } catch (Exception caughtException) {
            return caughtException;
        }
    }

    /**
     * 获取堆栈集合中的栈元素
     *
     * @param ip_traces
     * @return
     */
    public static StackTraceElement getStackTrace(StackTraceElement[] ip_traces) {

        if (ip_traces == null || ip_traces.length == 0) {
            return new StackTraceElement("Unknown", "Unknown", "Unknown", -1);
        }

        int index = -1;
        String className = null;
        String methodName = null;
        String thisClassName = SmsExceptionUtils.class.getName();
        do {
            index++;
            className = ip_traces[index].getClassName();
            methodName = ip_traces[index].getMethodName();
        } while (((thisClassName.equals(className) && "getException".equals(methodName)))
                && index < ip_traces.length - 1);

        if (index >= ip_traces.length) {
            index = 0;
        }
        return ip_traces[index];
    }


    public static void main(String[] args) {
        StackTraceElement[] stackTrace = new Exception().getStackTrace();
//        System.out.println(getException(new SmsException("123")));
       System.out.println(getException(new NoResourceFoundException(null, "21312")));
    }

}
