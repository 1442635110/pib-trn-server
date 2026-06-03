package com.pib.ibs.user.service.impl;

import java.nio.charset.StandardCharsets;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.stereotype.Service;

import com.pib.ibs.user.entity.IbsUserEntity;
import com.pib.ibs.user.model.dto.UserQueryRequest;
import com.pib.ibs.user.model.dto.UserQueryResponse;
import com.pib.ibs.user.model.vo.IbsUserinfoVo;
import com.pib.ibs.user.service.IIbsUserService;

@Service
public class UserQueryConsumer {

	private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(UserQueryConsumer.class);

	@Autowired
	private IIbsUserService ibsUserService;

	@Autowired
	private KafkaTemplate<String, Object> kafkaTemplate;

	@KafkaListener(topics = "User-request-topic", groupId = "UserQueryGroup")
	public void handleUserQuery(ConsumerRecord<String, Object> record) {
		// 1. 从 Header 中提取原始的 correlationId 字节数组
		byte[] correlationIdBytes = record.headers().lastHeader(KafkaHeaders.CORRELATION_ID).value();
		if (correlationIdBytes == null) {
			log.error("缺少 kafka_correlationId Header，无法处理请求");
			return;
		}
		// 转为字符串用于日志（使用 UTF-8，与生产者保持一致）
		String correlationIdStr = new String(correlationIdBytes, StandardCharsets.UTF_8);

		// 2. 解析请求体
		UserQueryRequest request = (UserQueryRequest) record.value();
		if (request == null) {
			log.error("收到空消息体，correlationId: {}", correlationIdStr);
			return;
		}
		Long userId = request.getUserId();
		log.info("收到账户查询请求，userId: {}, correlationId: {}", userId, correlationIdStr);

		// 3. 业务查询
		IbsUserinfoVo resultVo = null;
		String errorMsg = null;
		try {
			IbsUserEntity userEntity = ibsUserService.getById(userId);
			if (userEntity == null) {
				errorMsg = "账户不存在，userId=" + userId;
			} else {
				resultVo = new IbsUserinfoVo();
				BeanUtils.copyProperties(userEntity, resultVo);
			}
		} catch (Exception e) {
			errorMsg = "数据库查询异常: " + e.getMessage();
			log.error("查询账户失败", e);
		}

		// 4. 构建响应体（可选包含 correlationId 字符串）
		UserQueryResponse response = new UserQueryResponse(correlationIdStr, resultVo, errorMsg);

		// 5. 获取回复 Topic
		byte[] replyTopicBytes = record.headers().lastHeader(KafkaHeaders.REPLY_TOPIC).value();
		if (replyTopicBytes == null) {
			log.error("缺少 kafka_replyTopic Header，无法发送响应");
			return;
		}
		String replyTopic = new String(replyTopicBytes, StandardCharsets.UTF_8);

		// 6. 创建回复消息，并设置 correlationId Header
		ProducerRecord<String, Object> replyRecord = new ProducerRecord<>(replyTopic, correlationIdStr, response);
		replyRecord.headers().add(KafkaHeaders.CORRELATION_ID, correlationIdBytes);

		// 7. 发送回复
		kafkaTemplate.send(replyRecord);
		log.info("已发送回复，correlationId: {}, 回复Topic: {}", correlationIdStr, replyTopic);
	}
}