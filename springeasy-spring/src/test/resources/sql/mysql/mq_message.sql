CREATE TABLE mq_message (
	id                                  BIGINT                      PRIMARY KEY  COMMENT '主键ID',
	topic                               VARCHAR(200)                NOT NULL     COMMENT '主题',
	content                             LONGTEXT                    NOT NULL     COMMENT '内容',
	create_time                         DATETIME                    NOT NULL     COMMENT '创建时间',
	available_time                      DATETIME                    NOT NULL     COMMENT '可用时间'
) COMMENT = '消息';

CREATE INDEX idx_available_time_topic ON mq_message (available_time, topic);
