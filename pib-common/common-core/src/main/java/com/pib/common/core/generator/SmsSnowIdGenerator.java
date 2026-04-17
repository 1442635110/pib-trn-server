package com.pib.common.core.generator;

import com.pib.common.core.util.SmsIpUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.InetAddress;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicStampedReference;
/**
 * id生成器-采用雪花算法
 * @author sunpeishuo
 * @date 2025/8/11
 */
@Slf4j
public class SmsSnowIdGenerator implements SmsIdGenerator{
	
	private static Logger log = LoggerFactory.getLogger(SmsSnowIdGenerator.class);
	
    /**
     * 起始的时间戳
     */
    private final static long START_TIMESTAMP = 1480166465631L;

    /**
     * 每一部分占用的位数-序列号占用的位数
     */
    private final static long SEQUENCE_BIT = 12L;

    /**
     * 每一部分占用的位数-机器标识占用的位数
     */
    private final static long WORKER_ID_BIT = 10L;

    /**
     * 每一部分的最大值-计算序列号的最大值
     */
    private final static long MAX_SEQUENCE = -1L << SEQUENCE_BIT;

    /**
     * 每一部分的最大值-计算工作节点ID的最大值
     */
    private final static long MAX_WORKER_ID = ~(-1L << WORKER_ID_BIT);

    /**
     * 每一部分向左的位移-时间戳的偏移量
     */
    private final static long OFFSET_START_TIMESTAMP = WORKER_ID_BIT + SEQUENCE_BIT;

    /**
     * 每一部分向左的位移-工作节点ID的偏移量
     */
    private final static long OFFSET_WORKER_ID = SEQUENCE_BIT;

    /**
     * 每一部分向左的位移-当前工作节点的ID
     */
    private final long workerId;

    // 上一次生成ID时的时间戳和序列号
    private final AtomicStampedReference<SmsStampedSequence> lastStampedSequenceReference;

    /**
     * 单例模式的静态内部类持有者
     */
    private static class SmsSnowIdGeneratorHolder{
        private static final SmsSnowIdGenerator INSTANCE = new SmsSnowIdGenerator();
    }

    /**
     * 获取单例实例的方法
     */
    public static SmsSnowIdGenerator getInstance(){
        return SmsSnowIdGeneratorHolder.INSTANCE;
    }

    private SmsSnowIdGenerator(){
        this.workerId = initWorkerId();
        SmsStampedSequence smsStampedSequence = new SmsStampedSequence(START_TIMESTAMP, 0);
        lastStampedSequenceReference = new AtomicStampedReference<>(smsStampedSequence, 0);
    }

    /**
     * 私有构造函数，初始化workerId和lastStampedSequenceReference
     */
    public SmsSnowIdGenerator(long workerId){
        if (workerId < 0 || workerId > MAX_WORKER_ID){
            throw new IllegalArgumentException(String.format("worker id can't be grater than %d or less than 0", MAX_SEQUENCE));
        }
        this.workerId = initWorkerId();
        log.info("workId's binary : {}", StringUtils.leftPad(Long.toBinaryString(workerId), 10, "0"));
        SmsStampedSequence smsStampedSequence = new SmsStampedSequence(START_TIMESTAMP, 0);
        lastStampedSequenceReference = new AtomicStampedReference<>(smsStampedSequence, 0);
    }

    /**
     * 初始化工作节点ID的方法
     */
    private long initWorkerId() {
        InetAddress localAddress = SmsIpUtils.getLocalAddress();
        byte[] addressByte = localAddress.getAddress();
        // 根据IP地址的最后一部分计算工作节点ID
        long workId = (((addressByte[addressByte.length - 2] & 0B11) << Byte.SIZE) + (addressByte[addressByte.length -1] & 0xFF));
        log.info("current server's ip: " + localAddress + ", workId's binary : " + StringUtils.leftPad(Long.toBinaryString(workId), 10, "0"));
        return workId;
    }

    /**
     * 实现SmsIdGenerator接口中的nextId方法，生成下一个唯一ID
     */
    @Override
    public long nextId() {
        //版本号数组，用于AtomicStampedReference的版本控制
        int[] versionHolder = new int[1];
        while (true){
            SmsStampedSequence smsStampedSequence = lastStampedSequenceReference.get(versionHolder);// 获取上一次的时间戳和序列号
            long lastTimestamp = smsStampedSequence.timestamp;// 上一次的时间戳
            AtomicLong lastSequence = smsStampedSequence.sequence;// 上一次的序列号
            long currentTimestamp = this.timeGen();// 当前时间戳
            int compare = Long.compare(currentTimestamp, lastTimestamp);
            if (compare <= 0){
                long sequence = lastSequence.getAndIncrement();
                if ((sequence & MAX_SEQUENCE) == 0L){
                    return generatorId(lastTimestamp, sequence);
                }else {
                    long newFutureTimestamp = lastTimestamp + 1;
                    SmsStampedSequence nextSequence = new SmsStampedSequence(newFutureTimestamp, 0);
                    boolean set = lastStampedSequenceReference.compareAndSet(smsStampedSequence, nextSequence, versionHolder[0], versionHolder[0] + 1);
                    if (set){
                        sequence = nextSequence.sequence.getAndIncrement();
                        if ((sequence & MAX_SEQUENCE) == 0L){
                            return generatorId(newFutureTimestamp, sequence);
                        }
                    }

                }
            }else {
                SmsStampedSequence nextSequence = new SmsStampedSequence(currentTimestamp, 0);
                if (lastStampedSequenceReference.compareAndSet(smsStampedSequence, nextSequence, versionHolder[0], versionHolder[0] + 1)){
                    long sequence = nextSequence.sequence.getAndIncrement();
                    if ((sequence & MAX_SEQUENCE) == 0L){
                        return generatorId(currentTimestamp, sequence);
                    }else {
                        long newFutureTimestamp = currentTimestamp + 1;
                        SmsStampedSequence nextSequence2 = new SmsStampedSequence(newFutureTimestamp, 0);
                        boolean set = lastStampedSequenceReference.compareAndSet(nextSequence, nextSequence2, versionHolder[0] + 1, versionHolder[0] + 2);
                        if (set){
                            sequence = nextSequence2.sequence.getAndIncrement();
                            if ((sequence & MAX_SEQUENCE) == 0L){
                                return generatorId(newFutureTimestamp, sequence);
                            }
                        }
                    }
                }
            }

        }
    }

    private long generatorId(long timestamp, long sequence) {
        return (timestamp - START_TIMESTAMP) << (OFFSET_START_TIMESTAMP) | this.workerId << OFFSET_WORKER_ID | sequence;
    }

    protected long timeGen(){
        return System.currentTimeMillis();
    }

    static class SmsStampedSequence{

        private final AtomicLong sequence;

        private final long timestamp;

        public SmsStampedSequence(long timestamp, long sequence) {
            this.timestamp = timestamp;
            this.sequence = new AtomicLong(sequence);

        }
    }

    public static void main(String[ ] args) {
        System.out.println(getInstance().nextId());
    }
}
