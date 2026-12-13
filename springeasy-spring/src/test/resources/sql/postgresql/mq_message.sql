CREATE TABLE mq_message (
	id                                  INT8                        PRIMARY KEY,
	topic                               VARCHAR(200)                NOT NULL,
	content                             TEXT                        NOT NULL,
	create_time                         TIMESTAMP(0)                NOT NULL,
	available_time                      TIMESTAMP(0)
);
COMMENT ON TABLE mq_message IS '消息';
COMMENT ON COLUMN mq_message.id IS '主键ID';
COMMENT ON COLUMN mq_message.topic IS '主题';
COMMENT ON COLUMN mq_message.content IS '内容';
COMMENT ON COLUMN mq_message.create_time IS '创建时间';
COMMENT ON COLUMN mq_message.available_time IS '发送时间';

CREATE INDEX idx_mq_message_available_time_topic ON mq_message (available_time, topic);

