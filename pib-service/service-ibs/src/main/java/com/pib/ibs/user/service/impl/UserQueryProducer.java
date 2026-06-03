package com.pib.ibs.user.service.impl;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate;
import org.springframework.kafka.requestreply.RequestReplyFuture;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pib.ibs.user.model.dto.UserQueryRequest;
import com.pib.ibs.user.model.dto.UserQueryResponse;
import com.pib.ibs.user.model.vo.IbsUserinfoVo;

@Service
public class UserQueryProducer {

	private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(UserQueryProducer.class);

	@Autowired
	private ReplyingKafkaTemplate<String, Object, Object> replyingTemplate;

	@Autowired
	private ObjectMapper objectMapper; // Jackson

	public IbsUserinfoVo queryUserSync(Long UserId, long timeoutSeconds) {
		// 1. 创建请求消息
		String correlationId = UUID.randomUUID().toString();
		UserQueryRequest request = new UserQueryRequest(correlationId, UserId);

		ProducerRecord<String, Object> record = new ProducerRecord<>("User-request-topic", correlationId, // key
																											// 用于分区，也方便追踪
				request);
		// 设置回复Topic的Header（ReplyingKafkaTemplate需要）
		record.headers().add(new RecordHeader(KafkaHeaders.REPLY_TOPIC, "User-reply-topic".getBytes()));

		// 2. 发送并等待结果
		RequestReplyFuture<String, Object, Object> future = replyingTemplate.sendAndReceive(record);
		try {
			ConsumerRecord<String, Object> consumerRecord = future.get(timeoutSeconds, TimeUnit.SECONDS);
			// 3. 解析响应
			UserQueryResponse response = objectMapper.convertValue(consumerRecord.value(), UserQueryResponse.class);
			if (response.getErrorMsg() != null) {
				throw new RuntimeException("查询失败: " + response.getErrorMsg());
			}
			return response.getUserData();
		} catch (Exception e) {
			log.error("Kafka请求应答失败，UserId: {}", UserId, e);
			throw new RuntimeException("Kafka请求超时或失败", e);
		}
	}
}
