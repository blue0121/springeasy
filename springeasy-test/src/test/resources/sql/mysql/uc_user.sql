create table uc_user (
	id          int           primary key                  comment 'ID',
	name        varchar(20)   not null                     comment '名称',
	create_time datetime      not null                     comment '创建时间'
);