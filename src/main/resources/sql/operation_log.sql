-- 系统操作日志表：记录所有数据库变更操作的审计日志
-- 用途：跟踪用户对系统数据的所有增删改操作，支持操作追溯、问题排查和安全审计
CREATE TABLE sys_operation_log (
    -- 日志记录唯一标识，自增主键
                                   id SERIAL PRIMARY KEY,

    -- 操作人ID，关联系统用户表(users)的id字段
                                   operator_id INTEGER,

    -- 操作人姓名，冗余存储避免用户表数据变更导致日志信息失效
                                   operator_name VARCHAR(64) NOT NULL,

    -- 操作所属模块，如：outbound_order(出库单)、move_storage(移位单)、product(商品)等
                                   module VARCHAR(50) NOT NULL,

    -- 操作类型：ADD(新增)、UPDATE(更新)、DELETE(删除)、BATCH(批量操作)
                                   operation_type VARCHAR(20) NOT NULL,

    -- 操作描述，如："创建销售出库单"、"更新商品移位数量"、"删除无效预占记录"
                                   description VARCHAR(255),

    -- 操作执行时间，带时区的时间戳，确保跨时区环境下的时间准确性
                                   operation_time TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- 操作客户端IP地址，支持IPv4(如192.168.1.1)和IPv6(如2001:db8::1)格式
                                   ip_address VARCHAR(45),

    -- 操作请求的接口URL，如：/api/outbound-order、/api/move-storage/batch
                                   operation_url VARCHAR(255),

    -- 请求参数，JSON格式存储方法输入参数，便于复现操作场景
                                   request_params TEXT,

    -- 操作前数据，JSON格式存储变更前的记录状态，用于数据比对和恢复
                                   before_data TEXT,

    -- 操作后数据，JSON格式存储变更后的记录状态，用于数据比对
                                   after_data TEXT,

    -- 操作结果：SUCCESS(成功)、FAIL(失败)
                                   result VARCHAR(10) NOT NULL,

    -- 错误信息，仅当result为FAIL时记录异常详情，包含异常类型和堆栈信息
                                   error_msg TEXT,

    -- 约束定义：限制操作类型只能为指定值
                                   CONSTRAINT ck_operation_type CHECK (operation_type IN ('ADD', 'UPDATE', 'DELETE', 'BATCH')),

    -- 约束定义：限制操作结果只能为成功或失败
                                   CONSTRAINT ck_operation_result CHECK (result IN ('SUCCESS', 'FAIL'))
) WITH (
      OIDS = FALSE,  -- 不使用OID字段，节省存储空间
    fillfactor = 90  -- 日志表写入频繁，设置较高填充因子减少页分裂
    );

-- 按模块查询索引：优化按业务模块筛选日志的查询性能
CREATE INDEX idx_operation_log_module ON sys_operation_log(module);

-- 按操作人查询索引：优化按用户追溯操作记录的查询性能
CREATE INDEX idx_operation_log_operator ON sys_operation_log(operator_name);

-- 按时间范围查询索引：优化按时间段审计日志的查询性能
CREATE INDEX idx_operation_log_time ON sys_operation_log(operation_time);

-- 组合查询索引：优化按操作类型和结果筛选的查询，尤其适用于排查失败操作
CREATE INDEX idx_operation_log_type_result ON sys_operation_log(operation_type, result);
