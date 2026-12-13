package io.jutil.springeasy.spring.mq;

import io.jutil.springeasy.core.mq.Producer;
import io.jutil.springeasy.core.mq.ProducerTopic;
import io.jutil.springeasy.core.util.AssertUtil;
import io.jutil.springeasy.spring.mq.dao.MessageDao;
import io.jutil.springeasy.spring.mq.entity.Message;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Jin Zheng
 * @since 2026-08-15
 */
@Slf4j
@RequiredArgsConstructor
@Transactional(rollbackFor = Exception.class)
public class DbProducer implements Producer {
	private final MessageDao messageDao;

	@Override
	public void send(@NonNull ProducerTopic topic, @NonNull String content) {
		AssertUtil.notEmpty(content, "Content");
		var message = Message.from(topic, content);
		messageDao.insertOne(message);
	}

	@Override
	public void send(@NonNull ProducerTopic topic, @Nullable List<String> contentList) {
		if (contentList == null || contentList.isEmpty()) {
			return;
		}
		List<Message> messageList = new ArrayList<>();
		for (String content : contentList) {
			messageList.add(Message.from(topic, content));
		}
		messageDao.insertList(messageList);
	}
}
