CREATE TABLE mq_dead_letter (
	id                                  INT8                        PRIMARY KEY,
	message_id                          INT8                        NOT NULL,
	subscription_id                     INT8                        NOT NULL,
	topic                               VARCHAR(200)                NOT NULL,
	consumer_group                      VARCHAR(200)                NOT NULL,
	content                             TEXT                        NOT NULL,
	create_time                         TIMESTAMP(0)                NOT NULL
);
COMMENT ON TABLE mq_dead_letter IS '死信';
COMMENT ON COLUMN mq_dead_letter.id IS '主键ID';
COMMENT ON COLUMN mq_dead_letter.message_id IS '消息ID';
COMMENT ON COLUMN mq_dead_letter.subscription_id IS '订阅ID';
COMMENT ON COLUMN mq_dead_letter.topic IS '主题';
COMMENT ON COLUMN mq_dead_letter.consumer_group IS '消费组';
COMMENT ON COLUMN mq_dead_letter.content IS '内容';
COMMENT ON COLUMN mq_dead_letter.create_time IS '创建时间';

