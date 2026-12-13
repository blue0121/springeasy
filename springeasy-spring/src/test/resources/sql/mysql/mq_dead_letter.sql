CREATE TABLE mq_dead_letter (
	id                                  BIGINT                      PRIMARY KEY  COMMENT '主键ID',
	message_id                          BIGINT                      NOT NULL     COMMENT '消息ID',
	subscription_id                     BIGINT                      NOT NULL     COMMENT '订阅ID',
	topic                               VARCHAR(200)                NOT NULL     COMMENT '主题',
	consumer_group                      VARCHAR(200)                NOT NULL     COMMENT '消费组',
	content                             LONGTEXT                    NOT NULL     COMMENT '内容',
	create_time                         DATETIME                    NOT NULL     COMMENT '创建时间'
) COMMENT = '死信';
