-- 产品表测试数据
INSERT INTO product (product_code, product_name, specification, barcode, create_by, update_by) VALUES
                                                                                                   ('PROD001', '矿泉水', '500ml/瓶', '6901234567890', 'admin', 'admin'),
                                                                                                   ('PROD001', '矿泉水', '1.5L/瓶', '6901234567891', 'admin', 'admin'),
                                                                                                   ('PROD002', '笔记本', 'A4/50页', '6901234567892', 'admin', 'admin'),
                                                                                                   ('PROD003', '签字笔', '黑色/0.5mm', '6901234567893', 'admin', 'admin');


-- 物理仓库表测试数据
INSERT INTO repository (repository_code, repository_name, picking_order, create_by, update_by) VALUES
                                                                                                   ('WH001', '北京主仓', 1, 'admin', 'admin'),
                                                                                                   ('WH002', '上海副仓', 1, 'admin', 'admin');


-- 逻辑仓库表测试数据
INSERT INTO logic_repository (repository_id, logic_repository_code, logic_repository_name, picking_order, create_by, update_by) VALUES
                                                                                                                                    (1, 'LWH001', '饮料区', 1, 'admin', 'admin'),
                                                                                                                                    (1, 'LWH002', '文具区', 2, 'admin', 'admin'),
                                                                                                                                    (2, 'LWH001', '综合区', 1, 'admin', 'admin');


-- 补充物理仓库默认逻辑仓库
UPDATE repository SET default_logic_repository_id = 1 WHERE id = 1;
UPDATE repository SET default_logic_repository_id = 3 WHERE id = 2;


-- 库位表测试数据
INSERT INTO storage_location (storage_location_code, storage_location_name, repository_id, logic_repository_id, picking_serial, create_by, update_by) VALUES
                                                                                                                                                          ('A01-01-01', 'A区一层一号位', 1, 1, 1, 'admin', 'admin'),
                                                                                                                                                          ('A01-01-02', 'A区一层二号位', 1, 1, 2, 'admin', 'admin'),
                                                                                                                                                          ('B02-03-01', 'B区二层一号位', 1, 2, 1, 'admin', 'admin'),
                                                                                                                                                          ('B02-03-02', 'B区二层二号位', 1, 2, 2, 'admin', 'admin'),
                                                                                                                                                          ('C01-01-01', 'C区一层一号位', 2, 3, 1, 'admin', 'admin');


-- 仓库库存表测试数据
INSERT INTO repository_storage (repository_id, sku, product_count, locked_count, create_by, update_by) VALUES
                                                                                                           (1, 'PROD001#500ml/瓶', 500, 50, 'admin', 'admin'),
                                                                                                           (1, 'PROD001#1.5L/瓶', 200, 20, 'admin', 'admin'),
                                                                                                           (1, 'PROD002#A4/50页', 300, 30, 'admin', 'admin'),
                                                                                                           (1, 'PROD003#黑色/0.5mm', 400, 40, 'admin', 'admin'),
                                                                                                           (2, 'PROD001#500ml/瓶', 100, 0, 'admin', 'admin');


-- 逻辑仓库存表测试数据
INSERT INTO logic_repository_storage (repository_id, logic_repository_id, sku, product_count, locked_count, create_by, update_by) VALUES
                                                                                                                                      (1, 1, 'PROD001#500ml/瓶', 500, 50, 'admin', 'admin'),
                                                                                                                                      (1, 1, 'PROD001#1.5L/瓶', 200, 20, 'admin', 'admin'),
                                                                                                                                      (1, 2, 'PROD002#A4/50页', 300, 30, 'admin', 'admin'),
                                                                                                                                      (1, 2, 'PROD003#黑色/0.5mm', 400, 40, 'admin', 'admin'),
                                                                                                                                      (2, 3, 'PROD001#500ml/瓶', 100, 0, 'admin', 'admin');


-- 库位库存表测试数据
INSERT INTO location_storage (repository_id, logic_repository_id, storage_location_id, sku, product_count, locked_count, picking_serial, create_by, update_by) VALUES
                                                                                                                                                                   (1, 1, 1, 'PROD001#500ml/瓶', 300, 30, 1, 'admin', 'admin'),
                                                                                                                                                                   (1, 1, 2, 'PROD001#500ml/瓶', 200, 20, 2, 'admin', 'admin'),
                                                                                                                                                                   (1, 1, 2, 'PROD001#1.5L/瓶', 200, 20, 3, 'admin', 'admin'),
                                                                                                                                                                   (1, 2, 3, 'PROD002#A4/50页', 300, 30, 1, 'admin', 'admin'),
                                                                                                                                                                   (1, 2, 4, 'PROD003#黑色/0.5mm', 400, 40, 1, 'admin', 'admin'),
                                                                                                                                                                   (2, 3, 5, 'PROD001#500ml/瓶', 100, 0, 1, 'admin', 'admin');


-- 出库单表测试数据
INSERT INTO outbound_order (outbound_order_code, repository_id, lock_mode, status, mark, cancel_reason, create_by, update_by) VALUES
                                                                                                                                  ('OUT20250801001', 1, 1, 5, 1, NULL, 'admin', 'admin'),
                                                                                                                                  ('OUT20250801002', 1, 2, 4, 1, NULL, 'admin', 'admin'),
                                                                                                                                  ('OUT20250801003', 1, 1, 6, 1, '客户取消订单', 'admin', 'admin');


-- 出库单明细表测试数据
INSERT INTO outbound_order_detail (outbound_order_id, logic_repository_id, product_id, sku, required_count, locked_count, provided_count, shortage_count, create_by, update_by) VALUES
                                                                                                                                                                                    (1, 1, 1, 'PROD001#500ml/瓶', 100, 100, 100, 0, 'admin', 'admin'),
                                                                                                                                                                                    (1, 2, 3, 'PROD003#黑色/0.5mm', 50, 50, 50, 0, 'admin', 'admin'),
                                                                                                                                                                                    (2, 1, 2, 'PROD001#1.5L/瓶', 30, 30, 20, 0, 'admin', 'admin'),
                                                                                                                                                                                    (3, 2, 2, 'PROD002#A4/50页', 20, 20, 0, 20, 'admin', 'admin');


-- 移位单表测试数据
INSERT INTO move_storage (move_storage_code, repository_id, status, create_by, update_by) VALUES
                                                                                              ('MOVE20250801001', 1, 2, 'admin', 'admin'),
                                                                                              ('MOVE20250801002', 1, 1, 'admin', 'admin');


-- 移位明细表测试数据
INSERT INTO move_storage_detail (move_storage_id, from_logic_repo_id, to_logic_repo_id, from_storage_location_id, to_storage_location_id, sku, move_count, create_by, update_by) VALUES
                                                                                                                                                                                     (1, 1, 1, 1, 2, 'PROD001#500ml/瓶', 50, 'admin', 'admin'),
                                                                                                                                                                                     (2, 2, 2, 3, 4, 'PROD002#A4/50页', 100, 'admin', 'admin');


-- 库存操作日志表测试数据
INSERT INTO logging (order_code, order_type, repository_id, logic_repository_id, storage_location_id, sku, operated_storage_count, result, remark, create_by, update_by) VALUES
                                                                                                                                                                             ('OUT20250801001', 2, 1, 1, 1, 'PROD001#500ml/瓶', -100, 1, '正常出库', 'admin', 'admin'),
                                                                                                                                                                             ('OUT20250801001', 2, 1, 2, 4, 'PROD003#黑色/0.5mm', -50, 1, '正常出库', 'admin', 'admin'),
                                                                                                                                                                             ('MOVE20250801001', 3, 1, 1, 1, 'PROD001#500ml/瓶', -50, 1, '移位出库', 'admin', 'admin'),
                                                                                                                                                                             ('MOVE20250801001', 3, 1, 1, 2, 'PROD001#500ml/瓶', 50, 1, '移位入库', 'admin', 'admin'),
                                                                                                                                                                             ('OUT20250801003', 2, 1, 2, 3, 'PROD002#A4/50页', 0, 2, '订单取消，出库失败', 'admin', 'admin');


-- 预占结果表测试数据
INSERT INTO pre_occupation_result (order_id, order_detail_id, repository_id, logic_repository_id, sku, pre_occupied_count, status, cancel_time, create_by, update_by) VALUES
                                                                                                                                                                          (1, 1, 1, 1, 'PROD001#500ml/瓶', 100, 2, '2025-08-01 15:30:00', 'admin', 'admin'),
                                                                                                                                                                          (1, 2, 1, 2, 'PROD003#黑色/0.5mm', 50, 2, '2025-08-01 15:30:00', 'admin', 'admin'),
                                                                                                                                                                          (3, 4, 1, 2, 'PROD002#A4/50页', 20, 2, '2025-08-01 16:00:00', 'admin', 'admin');


-- 预配结果表测试数据
INSERT INTO pre_allocation_result (order_id, order_detail_id, repository_id, logic_repository_id, storage_location_id, sku, pre_allocated_count, status, cancel_time, create_by, update_by) VALUES
    (2, 3, 1, 1, 2, 'PROD001#1.5L/瓶', 30, 1, NULL, 'admin', 'admin');
