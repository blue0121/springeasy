CREATE TABLE mq_subscription (
	id                                  INT8                        PRIMARY KEY,
	message_id                          INT8                        NOT NULL,
	consumer_group                      VARCHAR(200)                NOT NULL,
	consumer_id                         VARCHAR(200)                NOT NULL,
	status                              INT2                        NOT NULL,
	retry_count                         INT4           DEFAULT 0    NOT NULL,
	create_time                         TIMESTAMP(0)                NOT NULL,
	expire_time                         TIMESTAMP(0)                NOT NULL,
	next_retry_time                     TIMESTAMP(0)
);
COMMENT ON TABLE mq_subscription IS '消息';
COMMENT ON COLUMN mq_subscription.id IS '主键ID';
COMMENT ON COLUMN mq_subscription.message_id IS '消息ID';
COMMENT ON COLUMN mq_subscription.consumer_group IS '消费组';
COMMENT ON COLUMN mq_subscription.consumer_id IS '消费者ID';
COMMENT ON COLUMN mq_subscription.status IS '状态';
COMMENT ON COLUMN mq_subscription.retry_count IS '重试次数';
COMMENT ON COLUMN mq_subscription.create_time IS '创建时间';
COMMENT ON COLUMN mq_subscription.expire_time IS '过期时间';
COMMENT ON COLUMN mq_subscription.next_retry_time IS '下次重试时间';

ALTER TABLE mq_subscription ADD CONSTRAINT fk_mq_subscription_message_id
	FOREIGN KEY (message_id) REFERENCES mq_message(id) ON DELETE CASCADE;

CREATE UNIQUE INDEX udx_mq_subscription_message_consumer_group
	ON mq_subscription (message_id, consumer_group);

