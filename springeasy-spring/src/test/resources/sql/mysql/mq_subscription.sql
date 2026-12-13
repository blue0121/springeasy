CREATE TABLE mq_subscription (
	id                                  BIGINT                      PRIMARY KEY  COMMENT '主键ID',
	message_id                          BIGINT                      NOT NULL     COMMENT '消息ID',
	consumer_group                      VARCHAR(200)                NOT NULL     COMMENT '消费组',
	consumer_id                         VARCHAR(40)                 NOT NULL     COMMENT '消费者ID',
	status                              TINYINT                     NOT NULL     COMMENT '状态',
	retry_count                         INT             DEFAULT 0   NOT NULL     COMMENT '重试次数',
	create_time                         DATETIME                    NOT NULL     COMMENT '创建时间',
	expire_time                         DATETIME                    NOT NULL     COMMENT '过期时间',
	next_retry_time                     DATETIME                                 COMMENT '下次重试时间'
) COMMENT = '订阅';

ALTER TABLE mq_subscription ADD CONSTRAINT fk_mq_subscription_message_id
	FOREIGN KEY (message_id) REFERENCES mq_message(id) ON DELETE CASCADE;

CREATE UNIQUE INDEX udx_message_consumer_group ON mq_subscription (message_id, consumer_group);
