-- 存储商品基础信息，每条记录代表唯一规格的产品
DROP TABLE IF EXISTS product;
CREATE TABLE product
(
    id            INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY, -- 产品唯一标识，自增主键
    product_code  VARCHAR(128) NOT NULL,                            -- 货号：产品业务编码（如"PROD001"）
    product_name  VARCHAR(256) NOT NULL,                            -- 品名：产品名称（如"矿泉水"）
    specification VARCHAR(256) NOT NULL,                            -- 规格：产品参数（如"500ml/瓶"）
    barcode       VARCHAR(128) NOT NULL,                            -- 条码：商品唯一标识（扫码用）
    deleted       INTEGER   DEFAULT 0,                              -- 软删除：0-未删，1-已删
    create_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,              -- 创建时间
    create_by     VARCHAR(128),                                     -- 创建人
    update_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,              -- 更新时间
    update_by     VARCHAR(128),                                     -- 更新人
    -- 唯一约束：货号+规格组合唯一（SKU基础）
    CONSTRAINT uk_product_code_spec UNIQUE (product_code, specification),
    -- 唯一约束：条码全局唯一
    CONSTRAINT uk_product_barcode UNIQUE (barcode)
);
-- 索引：优化货号查询性能
CREATE INDEX idx_product_code ON product (product_code);
-- 索引：优化条码查询（仅包含未删除数据）
CREATE INDEX idx_product_barcode ON product (barcode) WHERE deleted = 0;


-- 2. 物理仓库表（无依赖）
-- 存储实际仓储空间信息，代表真实仓库地点
DROP TABLE IF EXISTS repository;
CREATE TABLE repository
(
    id                          INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY, -- 仓库ID，自增主键
    repository_code             VARCHAR(128) NOT NULL,                            -- 仓库编码（如"WH001"）
    repository_name             VARCHAR(256) NOT NULL,                            -- 仓库名称（如"北京主仓"）
    default_logic_repository_id INTEGER,                                          -- 默认逻辑仓库ID（后续关联）
    picking_order               INTEGER      NOT NULL DEFAULT 1,                  -- 拣货顺序：1-升序，2-降序
    deleted                     INTEGER               DEFAULT 0,                  -- 软删除标记
    create_at                   TIMESTAMP             DEFAULT CURRENT_TIMESTAMP,  -- 创建时间
    create_by                   VARCHAR(128),                                     -- 创建人
    update_at                   TIMESTAMP             DEFAULT CURRENT_TIMESTAMP,  -- 更新时间
    update_by                   VARCHAR(128),                                     -- 更新人
    -- 唯一约束：仓库编码唯一
    CONSTRAINT uk_repository_code UNIQUE (repository_code)
);
-- 索引：优化仓库编码查询（仅未删除数据）
CREATE INDEX idx_repository_code ON repository (repository_code) WHERE deleted = 0;


-- 3. 逻辑仓库表（依赖物理仓库表）
-- 物理仓库内的虚拟分区（如按品类划分）
DROP TABLE IF EXISTS logic_repository;
CREATE TABLE logic_repository
(
    id                    INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY, -- 逻辑仓库ID
    repository_id         INTEGER      NOT NULL,                            -- 所属物理仓库ID
    logic_repository_code VARCHAR(128) NOT NULL,                            -- 逻辑仓库编码（如"LWH001"）
    logic_repository_name VARCHAR(256) NOT NULL,                            -- 逻辑仓库名称（如"饮料区"）
    picking_order         INTEGER      NOT NULL DEFAULT 1,                  -- 拣货顺序
    deleted               INTEGER               DEFAULT 0,                  -- 软删除标记
    create_at             TIMESTAMP             DEFAULT CURRENT_TIMESTAMP,  -- 创建时间
    create_by             VARCHAR(128),                                     -- 创建人
    update_at             TIMESTAMP             DEFAULT CURRENT_TIMESTAMP,  -- 更新时间
    update_by             VARCHAR(128),                                     -- 更新人
    -- 唯一约束：同一物理仓库内编码唯一
    CONSTRAINT uk_logic_repo_code UNIQUE (repository_id, logic_repository_code),
    -- 外键约束：关联物理仓库（级联删除）
    CONSTRAINT fk_logic_repo_repository FOREIGN KEY (repository_id)
        REFERENCES repository (id) ON DELETE CASCADE
);
-- 索引：优化按物理仓库查询
CREATE INDEX idx_logic_repo_repo_id ON logic_repository (repository_id) WHERE deleted = 0;

-- 补充物理仓库表的外键（依赖逻辑仓库表创建完成）
ALTER TABLE repository
    ADD CONSTRAINT fk_repo_default_logic
        FOREIGN KEY (default_logic_repository_id) REFERENCES logic_repository (id) ON DELETE SET NULL;


-- 4. 库位表（依赖物理仓库表和逻辑仓库表）
-- 物理仓库内的具体存储位置（如货架货位）
DROP TABLE IF EXISTS storage_location;
CREATE TABLE storage_location
(
    id                    INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY, -- 库位ID
    storage_location_code VARCHAR(128) NOT NULL,                            -- 库位编码（如"A01-01-01"）
    storage_location_name VARCHAR(256) NOT NULL,                            -- 库位名称（如"A区一层一号位"）
    repository_id         INTEGER      NOT NULL,                            -- 所属物理仓库ID
    logic_repository_id   INTEGER      NOT NULL,                            -- 所属逻辑仓库ID
    picking_serial        INTEGER,                                          -- 拣货序号（影响路径）
    deleted               INTEGER   DEFAULT 0,                              -- 软删除标记
    create_at             TIMESTAMP DEFAULT CURRENT_TIMESTAMP,              -- 创建时间
    create_by             VARCHAR(128),                                     -- 创建人
    update_at             TIMESTAMP DEFAULT CURRENT_TIMESTAMP,              -- 更新时间
    update_by             VARCHAR(128),                                     -- 更新人
    -- 唯一约束：同一仓库内库位编码唯一
    CONSTRAINT uk_storage_location_code UNIQUE (repository_id, storage_location_code),
    -- 外键约束：关联物理仓库（级联删除）
    CONSTRAINT fk_location_repository FOREIGN KEY (repository_id)
        REFERENCES repository (id) ON DELETE CASCADE,
    -- 外键约束：关联逻辑仓库（级联删除）
    CONSTRAINT fk_location_logic_repo FOREIGN KEY (logic_repository_id)
        REFERENCES logic_repository (id) ON DELETE CASCADE
);
-- 索引：按逻辑仓库查询
CREATE INDEX idx_location_logic_repo ON storage_location (logic_repository_id) WHERE deleted = 0;
-- 索引：按物理仓库查询
CREATE INDEX idx_location_repo_id ON storage_location (repository_id) WHERE deleted = 0;


-- 5. 仓库库存表（依赖物理仓库表）
-- 物理仓库级总库存（汇总所有逻辑仓库库存）
DROP TABLE IF EXISTS repository_storage;
CREATE TABLE repository_storage
(
    id            INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY, -- 库存记录ID
    repository_id INTEGER      NOT NULL,                            -- 所属物理仓库ID
    sku           VARCHAR(256) NOT NULL,                            -- 商品SKU（货号#规格）
    product_count INTEGER      NOT NULL DEFAULT 0,                  -- 总库存数量
    locked_count  INTEGER      NOT NULL DEFAULT 0,                  -- 锁定库存数量（预占/预配）
    create_at     TIMESTAMP             DEFAULT CURRENT_TIMESTAMP,  -- 创建时间
    create_by     VARCHAR(128),                                     -- 创建人
    update_at     TIMESTAMP             DEFAULT CURRENT_TIMESTAMP,  -- 更新时间
    update_by     VARCHAR(128),                                     -- 更新人
    -- 唯一约束：同一仓库内SKU唯一
    CONSTRAINT uk_repo_storage_sku UNIQUE (repository_id, sku),
    -- 外键约束：关联物理仓库（级联删除）
    CONSTRAINT fk_repo_storage_repo FOREIGN KEY (repository_id)
        REFERENCES repository (id) ON DELETE CASCADE,
    -- 检查约束：锁定库存不超过总库存
    CONSTRAINT chk_repo_storage_locked CHECK (locked_count <= product_count),
    -- 检查约束：SKU格式校验（含#分隔符）
    CONSTRAINT chk_repo_sku_format CHECK (sku LIKE '%#%')
);
-- 索引：优化仓库+SKU查询
CREATE INDEX idx_repo_storage_sku_repo ON repository_storage (repository_id, sku);


-- 6. 逻辑仓库存表（依赖物理仓库表和逻辑仓库表）
-- 逻辑仓库级库存（汇总该分区下所有库位库存）
DROP TABLE IF EXISTS logic_repository_storage;
CREATE TABLE logic_repository_storage
(
    id                  INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY, -- 库存记录ID
    repository_id       INTEGER      NOT NULL,                            -- 所属物理仓库ID
    logic_repository_id INTEGER      NOT NULL,                            -- 所属逻辑仓库ID
    sku                 VARCHAR(256) NOT NULL,                            -- 商品SKU
    product_count       INTEGER      NOT NULL DEFAULT 0,                  -- 总库存数量
    locked_count        INTEGER      NOT NULL DEFAULT 0,                  -- 锁定库存数量
    create_at           TIMESTAMP             DEFAULT CURRENT_TIMESTAMP,  -- 创建时间
    create_by           VARCHAR(128),                                     -- 创建人
    update_at           TIMESTAMP             DEFAULT CURRENT_TIMESTAMP,  -- 更新时间
    update_by           VARCHAR(128),                                     -- 更新人
    -- 唯一约束：同一逻辑仓库内SKU唯一
    CONSTRAINT uk_logic_repo_storage_sku UNIQUE (logic_repository_id, sku),
    -- 外键约束：关联物理仓库
    CONSTRAINT fk_logic_storage_repo FOREIGN KEY (repository_id)
        REFERENCES repository (id) ON DELETE CASCADE,
    -- 外键约束：关联逻辑仓库
    CONSTRAINT fk_logic_storage_logic_repo FOREIGN KEY (logic_repository_id)
        REFERENCES logic_repository (id) ON DELETE CASCADE,
    -- 检查约束：锁定库存不超过总库存
    CONSTRAINT chk_logic_storage_locked CHECK (locked_count <= product_count),
    -- 检查约束：SKU格式校验
    CONSTRAINT chk_logic_sku_format CHECK (sku LIKE '%#%')
);
-- 索引：优化逻辑仓库+SKU查询
CREATE INDEX idx_logic_storage_sku_logic ON logic_repository_storage (logic_repository_id, sku);


-- 7. 库位库存表（依赖物理仓库表、逻辑仓库表和库位表）
-- 具体库位的库存记录（最细粒度库存）
DROP TABLE IF EXISTS location_storage;
CREATE TABLE location_storage
(
    id                  INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY, -- 库存记录ID
    repository_id       INTEGER      NOT NULL,                            -- 所属物理仓库ID
    logic_repository_id INTEGER      NOT NULL,                            -- 所属逻辑仓库ID
    storage_location_id INTEGER      NOT NULL,                            -- 所属库位ID
    sku                 VARCHAR(256) NOT NULL,                            -- 商品SKU
    product_count       INTEGER      NOT NULL DEFAULT 0,                  -- 库存数量
    locked_count        INTEGER      NOT NULL DEFAULT 0,                  -- 锁定库存数量
    picking_serial      INTEGER      NOT NULL DEFAULT 0,                  -- 拣货序号
    create_at           TIMESTAMP             DEFAULT CURRENT_TIMESTAMP,  -- 创建时间
    create_by           VARCHAR(128),                                     -- 创建人
    update_at           TIMESTAMP             DEFAULT CURRENT_TIMESTAMP,  -- 更新时间
    update_by           VARCHAR(128),                                     -- 更新人
    -- 唯一约束：同一库位内SKU唯一
    CONSTRAINT uk_location_storage_sku UNIQUE (storage_location_id, sku),
    -- 外键约束：关联物理仓库
    CONSTRAINT fk_location_storage_repo FOREIGN KEY (repository_id)
        REFERENCES repository (id) ON DELETE CASCADE,
    -- 外键约束：关联逻辑仓库
    CONSTRAINT fk_location_storage_logic_repo FOREIGN KEY (logic_repository_id)
        REFERENCES logic_repository (id) ON DELETE CASCADE,
    -- 外键约束：关联库位
    CONSTRAINT fk_location_storage_location FOREIGN KEY (storage_location_id)
        REFERENCES storage_location (id) ON DELETE CASCADE,
    -- 检查约束：锁定库存不超过总库存
    CONSTRAINT chk_location_storage_locked CHECK (locked_count <= product_count),
    -- 检查约束：SKU格式校验
    CONSTRAINT chk_location_sku_format CHECK (sku LIKE '%#%')
);
-- 索引：按库位查询
CREATE INDEX idx_location_storage_location ON location_storage (storage_location_id);
-- 索引：按逻辑仓库+SKU查询
CREATE INDEX idx_location_storage_logic_sku ON location_storage (logic_repository_id, sku);


-- 8. 出库单表（依赖物理仓库表）
-- 记录商品出库主订单信息
DROP TABLE IF EXISTS outbound_order;
CREATE TABLE outbound_order
(
    id                  INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY, -- 出库单ID
    outbound_order_code VARCHAR(128) NOT NULL,                            -- 出库单号（如"OUT20250806001"）
    repository_id       INTEGER      NOT NULL,                            -- 出库物理仓库ID
    lock_mode           INTEGER      NOT NULL DEFAULT 1,                  -- 锁库模式：1-预占，2-预配
    status              INTEGER      NOT NULL DEFAULT 1,                  -- 状态：1-暂存，2-待审核，3-待配货，4-配货中，5-已发货，6-已取消
    mark                INTEGER      NOT NULL DEFAULT 1,                  -- 标记：1-正常，2-缺货
    cancel_reason       VARCHAR(512),                                     -- 取消原因（状态6时必填）
    create_at           TIMESTAMP             DEFAULT CURRENT_TIMESTAMP,  -- 创建时间
    create_by           VARCHAR(128),                                     -- 创建人
    update_at           TIMESTAMP             DEFAULT CURRENT_TIMESTAMP,  -- 更新时间
    update_by           VARCHAR(128),                                     -- 更新人
    -- 唯一约束：出库单号唯一
    CONSTRAINT uk_outbound_order_code UNIQUE (outbound_order_code),
    -- 外键约束：关联物理仓库（禁止删除）
    CONSTRAINT fk_outbound_repo FOREIGN KEY (repository_id)
        REFERENCES repository (id) ON DELETE RESTRICT,
    -- 检查约束：状态取值范围限制
    CONSTRAINT chk_outbound_status CHECK (status IN (1, 2, 3, 4, 5, 6))
);
-- 索引：按单号查询
CREATE INDEX idx_outbound_order_code ON outbound_order (outbound_order_code);
-- 索引：按仓库+状态查询
CREATE INDEX idx_outbound_repo_status ON outbound_order (repository_id, status);


-- 9. 出库单明细表（依赖出库单表、逻辑仓库表和产品表）
-- 记录出库单中的具体商品需求
DROP TABLE IF EXISTS outbound_order_detail;
CREATE TABLE outbound_order_detail
(
    id                  INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY, -- 明细ID
    outbound_order_id   INTEGER      NOT NULL,                            -- 关联出库单ID
    logic_repository_id INTEGER      NOT NULL,                            -- 出库逻辑仓库ID
    product_id          INTEGER      NOT NULL,                            -- 关联产品ID
    sku                 VARCHAR(256) NOT NULL,                            -- 商品SKU
    required_count      INTEGER      NOT NULL,                            -- 需求数量
    locked_count        INTEGER      NOT NULL DEFAULT 0,                  -- 锁定数量
    provided_count      INTEGER      NOT NULL DEFAULT 0,                  -- 已配数量
    shortage_count      INTEGER      NOT NULL DEFAULT 0,                  -- 缺货数量
    create_at           TIMESTAMP             DEFAULT CURRENT_TIMESTAMP,  -- 创建时间
    create_by           VARCHAR(128),                                     -- 创建人
    update_at           TIMESTAMP             DEFAULT CURRENT_TIMESTAMP,  -- 更新时间
    update_by           VARCHAR(128),                                     -- 更新人
    -- 外键约束：关联出库单（级联删除）
    CONSTRAINT fk_outbound_detail_order FOREIGN KEY (outbound_order_id)
        REFERENCES outbound_order (id) ON DELETE CASCADE,
    -- 外键约束：关联逻辑仓库（禁止删除）
    CONSTRAINT fk_outbound_detail_logic_repo FOREIGN KEY (logic_repository_id)
        REFERENCES logic_repository (id) ON DELETE RESTRICT,
    -- 外键约束：关联产品（禁止删除）
    CONSTRAINT fk_outbound_detail_product FOREIGN KEY (product_id)
        REFERENCES product (id) ON DELETE RESTRICT,
    -- 检查约束：SKU格式校验
    CONSTRAINT chk_outbound_sku_format CHECK (sku LIKE '%#%'),
    -- 检查约束：数量非负约束
    CONSTRAINT chk_outbound_counts CHECK (required_count >= 0 AND locked_count >= 0 AND provided_count >= 0)
);
-- 索引：按订单ID查询
CREATE INDEX idx_outbound_detail_order ON outbound_order_detail (outbound_order_id);
-- 索引：按逻辑仓库+SKU查询
CREATE INDEX idx_outbound_detail_logic_sku ON outbound_order_detail (logic_repository_id, sku);


-- 10. 移位单表（依赖物理仓库表）
-- 记录仓库内商品移位主订单信息（同一物理仓库内）
DROP TABLE IF EXISTS move_storage;
CREATE TABLE move_storage
(
    id                INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY, -- 移位单ID
    move_storage_code VARCHAR(128) NOT NULL,                            -- 移位单号（如"MOVE20250806001"）
    repository_id     INTEGER      NOT NULL,                            -- 操作物理仓库ID
    status            INTEGER      NOT NULL DEFAULT 1,                  -- 状态：1-待执行，2-已完成，3-已取消
    create_at         TIMESTAMP             DEFAULT CURRENT_TIMESTAMP,  -- 创建时间
    create_by         VARCHAR(128),                                     -- 创建人
    update_at         TIMESTAMP             DEFAULT CURRENT_TIMESTAMP,  -- 更新时间
    update_by         VARCHAR(128),                                     -- 更新人
    -- 唯一约束：移位单号唯一
    CONSTRAINT uk_move_storage_code UNIQUE (move_storage_code),
    -- 外键约束：关联物理仓库（禁止删除）
    CONSTRAINT fk_move_repo FOREIGN KEY (repository_id)
        REFERENCES repository (id) ON DELETE RESTRICT,
    -- 检查约束：状态取值范围
    CONSTRAINT chk_move_status CHECK (status IN (1, 2, 3))
);
-- 索引：按单号查询
CREATE INDEX idx_move_storage_code ON move_storage (move_storage_code);
-- 索引：按仓库+状态查询
CREATE INDEX idx_move_repo_status ON move_storage (repository_id, status);


-- 11. 移位明细表（依赖移位单表、逻辑仓库表和库位表）
-- 记录移位单中的具体商品移位信息
DROP TABLE IF EXISTS move_storage_detail;
CREATE TABLE move_storage_detail
(
    id                       INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY, -- 明细ID
    move_storage_id          INTEGER      NOT NULL,                            -- 关联移位单ID
    from_logic_repo_id       INTEGER      NOT NULL,                            -- 移出逻辑仓库ID
    to_logic_repo_id         INTEGER      NOT NULL,                            -- 移入逻辑仓库ID
    from_storage_location_id INTEGER      NOT NULL,                            -- 移出库位ID
    to_storage_location_id   INTEGER      NOT NULL,                            -- 移入库位ID
    sku                      VARCHAR(256) NOT NULL,                            -- 商品SKU
    move_count               INTEGER      NOT NULL,                            -- 移位数量
    create_at                TIMESTAMP DEFAULT CURRENT_TIMESTAMP,              -- 创建时间
    create_by                VARCHAR(128),                                     -- 创建人
    update_at                TIMESTAMP DEFAULT CURRENT_TIMESTAMP,              -- 更新时间
    update_by                VARCHAR(128),                                     -- 更新人
    -- 外键约束：关联移位单（级联删除）
    CONSTRAINT fk_move_detail_main FOREIGN KEY (move_storage_id)
        REFERENCES move_storage (id) ON DELETE CASCADE,
    -- 外键约束：关联移出逻辑仓库
    CONSTRAINT fk_move_from_logic_repo FOREIGN KEY (from_logic_repo_id)
        REFERENCES logic_repository (id) ON DELETE RESTRICT,
    -- 外键约束：关联移入逻辑仓库
    CONSTRAINT fk_move_to_logic_repo FOREIGN KEY (to_logic_repo_id)
        REFERENCES logic_repository (id) ON DELETE RESTRICT,
    -- 外键约束：关联移出库位
    CONSTRAINT fk_move_from_location FOREIGN KEY (from_storage_location_id)
        REFERENCES storage_location (id) ON DELETE RESTRICT,
    -- 外键约束：关联移入库位
    CONSTRAINT fk_move_to_location FOREIGN KEY (to_storage_location_id)
        REFERENCES storage_location (id) ON DELETE RESTRICT,
    -- 检查约束：移位数量为正数
    CONSTRAINT chk_move_count_positive CHECK (move_count > 0),
    -- 检查约束：SKU格式校验
    CONSTRAINT chk_move_sku_format CHECK (sku LIKE '%#%')
);


-- 12. 库存操作日志表（依赖物理仓库表、逻辑仓库表和库位表）
-- 记录所有库存变动（用于审计和追溯）
DROP TABLE IF EXISTS logging;
CREATE TABLE logging
(
    id                     INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY, -- 日志ID
    order_code             VARCHAR(128),                                     -- 关联单据号
    order_type             INTEGER      NOT NULL,                            -- 操作类型：1-入库，2-出库，3-移位，4-预配，5-预占
    repository_id          INTEGER      NOT NULL,                            -- 操作物理仓库ID
    logic_repository_id    INTEGER      NOT NULL,                            -- 操作逻辑仓库ID
    storage_location_id    INTEGER      NOT NULL,                            -- 操作库位ID
    sku                    VARCHAR(256) NOT NULL,                            -- 商品SKU
    operated_storage_count INTEGER      NOT NULL,                            -- 变动数量（正负）
    result                 INTEGER      NOT NULL DEFAULT 1,                  -- 结果：1-成功，2-失败
    remark                 VARCHAR(512),                                     -- 备注（失败原因等）
    create_at              TIMESTAMP             DEFAULT CURRENT_TIMESTAMP,  -- 操作时间
    create_by              VARCHAR(128),                                     -- 操作人
    update_at              TIMESTAMP             DEFAULT CURRENT_TIMESTAMP,  -- 更新时间
    update_by              VARCHAR(128),                                     -- 更新人
    -- 外键约束：关联物理仓库
    CONSTRAINT fk_log_repo FOREIGN KEY (repository_id)
        REFERENCES repository (id) ON DELETE RESTRICT,
    -- 外键约束：关联逻辑仓库
    CONSTRAINT fk_log_logic_repo FOREIGN KEY (logic_repository_id)
        REFERENCES logic_repository (id) ON DELETE RESTRICT,
    -- 外键约束：关联库位
    CONSTRAINT fk_log_location FOREIGN KEY (storage_location_id)
        REFERENCES storage_location (id) ON DELETE RESTRICT,
    -- 检查约束：操作类型取值范围
    CONSTRAINT chk_log_order_type CHECK (order_type IN (1, 2, 3, 4, 5)),
    -- 检查约束：SKU格式校验
    CONSTRAINT chk_log_sku_format CHECK (sku LIKE '%#%')
);
-- 索引：按时间+仓库查询
CREATE INDEX idx_log_time_repo ON logging (create_at, repository_id);
-- 索引：按操作类型+仓库查询
CREATE INDEX idx_log_order_type ON logging (order_type, repository_id);


-- 13. 预占结果表（依赖出库单表、出库单明细表、物理仓库表和逻辑仓库表）
-- 记录出库单预占逻辑仓库库存的结果
DROP TABLE IF EXISTS pre_occupation_result;
CREATE TABLE pre_occupation_result
(
    id                  INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY, -- 预占记录ID
    order_id            INTEGER      NOT NULL,                            -- 关联出库单ID
    order_detail_id     INTEGER      NOT NULL,                            -- 关联出库单明细ID
    repository_id       INTEGER      NOT NULL,                            -- 物理仓库ID
    logic_repository_id INTEGER      NOT NULL,                            -- 预占逻辑仓库ID
    sku                 VARCHAR(256) NOT NULL,                            -- 商品SKU
    pre_occupied_count  INTEGER      NOT NULL,                            -- 预占数量
    status              INTEGER      NOT NULL DEFAULT 1,                  -- 状态：1-有效，2-已取消
    cancel_time         TIMESTAMP,                                        -- 取消时间
    create_at           TIMESTAMP             DEFAULT CURRENT_TIMESTAMP,  -- 创建时间
    create_by           VARCHAR(128),                                     -- 创建人
    update_at           TIMESTAMP             DEFAULT CURRENT_TIMESTAMP,  -- 更新时间
    update_by           VARCHAR(128),                                     -- 更新人
    -- 外键约束：关联出库单
    CONSTRAINT fk_pre_occupy_order FOREIGN KEY (order_id)
        REFERENCES outbound_order (id) ON DELETE CASCADE,
    -- 外键约束：关联明细
    CONSTRAINT fk_pre_occupy_detail FOREIGN KEY (order_detail_id)
        REFERENCES outbound_order_detail (id) ON DELETE CASCADE,
    -- 外键约束：关联物理仓库
    CONSTRAINT fk_pre_occupy_repo FOREIGN KEY (repository_id)
        REFERENCES repository (id) ON DELETE RESTRICT,
    -- 外键约束：关联逻辑仓库
    CONSTRAINT fk_pre_occupy_logic_repo FOREIGN KEY (logic_repository_id)
        REFERENCES logic_repository (id) ON DELETE RESTRICT,
    -- 检查约束：预占数量为正数
    CONSTRAINT chk_pre_occupy_count CHECK (pre_occupied_count > 0),
    -- 检查约束：状态取值范围
    CONSTRAINT chk_pre_occupy_status CHECK (status IN (1, 2)),
    -- 检查约束：SKU格式校验
    CONSTRAINT chk_pre_occupy_sku_format CHECK (sku LIKE '%#%')
);
-- 索引：按订单查询
CREATE INDEX idx_pre_occupy_order ON pre_occupation_result (order_id);
-- 索引：按逻辑仓库+SKU+状态查询
CREATE INDEX idx_pre_occupy_logic_sku_status ON pre_occupation_result (logic_repository_id, sku, status);


-- 14. 预配结果表（依赖出库单表、出库单明细表、物理仓库表、逻辑仓库表和库位表）
-- 记录出库单预配库位库存的结果
DROP TABLE IF EXISTS pre_allocation_result;
CREATE TABLE pre_allocation_result
(
    id                  INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY, -- 预配记录ID
    order_id            INTEGER      NOT NULL,                            -- 关联出库单ID
    order_detail_id     INTEGER      NOT NULL,                            -- 关联出库单明细ID
    repository_id       INTEGER      NOT NULL,                            -- 物理仓库ID
    logic_repository_id INTEGER      NOT NULL,                            -- 预配逻辑仓库ID
    storage_location_id INTEGER      NOT NULL,                            -- 预配库位ID
    sku                 VARCHAR(256) NOT NULL,                            -- 商品SKU
    pre_allocated_count INTEGER      NOT NULL,                            -- 预配数量
    status              INTEGER      NOT NULL DEFAULT 1,                  -- 状态：1-有效，2-已取消
    cancel_time         TIMESTAMP,                                        -- 取消时间
    create_at           TIMESTAMP             DEFAULT CURRENT_TIMESTAMP,  -- 创建时间
    create_by           VARCHAR(128),                                     -- 创建人
    update_at           TIMESTAMP             DEFAULT CURRENT_TIMESTAMP,  -- 更新时间
    update_by           VARCHAR(128),                                     -- 更新人
    -- 外键约束：关联出库单
    CONSTRAINT fk_pre_alloc_order FOREIGN KEY (order_id)
        REFERENCES outbound_order (id) ON DELETE CASCADE,
    -- 外键约束：关联明细
    CONSTRAINT fk_pre_alloc_detail FOREIGN KEY (order_detail_id)
        REFERENCES outbound_order_detail (id) ON DELETE CASCADE,
    -- 外键约束：关联物理仓库
    CONSTRAINT fk_pre_alloc_repo FOREIGN KEY (repository_id)
        REFERENCES repository (id) ON DELETE RESTRICT,
    -- 外键约束：关联逻辑仓库
    CONSTRAINT fk_pre_alloc_logic_repo FOREIGN KEY (logic_repository_id)
        REFERENCES logic_repository (id) ON DELETE RESTRICT,
    -- 外键约束：关联库位
    CONSTRAINT fk_pre_alloc_location FOREIGN KEY (storage_location_id)
        REFERENCES storage_location (id) ON DELETE RESTRICT,
    -- 检查约束：预配数量为正数
    CONSTRAINT chk_pre_alloc_count CHECK (pre_allocated_count > 0),
    -- 检查约束：状态取值范围
    CONSTRAINT chk_pre_alloc_status CHECK (status IN (1, 2)),
    -- 检查约束：SKU格式校验
    CONSTRAINT chk_pre_alloc_sku_format CHECK (sku LIKE '%#%')
);
-- 索引：按订单查询
CREATE INDEX idx_pre_alloc_order ON pre_allocation_result (order_id);
-- 索引：按库位+状态查询
CREATE INDEX idx_pre_alloc_location_status ON pre_allocation_result (storage_location_id, status);


-- 每日库存统计表：按物理仓库维度统计
CREATE TABLE public.daily_inventory_stat (
                                             id SERIAL PRIMARY KEY,
                                             stat_date DATE NOT NULL, -- 统计日期
                                             repository_id INTEGER NOT NULL, -- 物理仓库ID
                                             repository_code VARCHAR(64), -- 物理仓库编码
                                             in_count INTEGER DEFAULT 0, -- 当日入库总数
                                             out_count INTEGER DEFAULT 0, -- 当日出库总数
                                             begin_stock INTEGER DEFAULT 0, -- 当日期初库存
                                             end_stock INTEGER DEFAULT 0, -- 当日期末库存
                                             create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP, -- 记录创建时间
                                             update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP, -- 记录更新时间
                                             CONSTRAINT uk_stat_date_repo UNIQUE (stat_date, repository_id) -- 确保同一仓库每日只统计一次
);

-- 创建索引提升查询性能
CREATE INDEX idx_stat_date ON public.daily_inventory_stat (stat_date);
CREATE INDEX idx_repository_id ON public.daily_inventory_stat (repository_id);
CREATE INDEX idx_stat_date_repo ON public.daily_inventory_stat (stat_date, repository_id);
