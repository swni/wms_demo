package com.shendu.wms.service.impl;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.shendu.wms.entity.*;
import com.shendu.wms.mapper.*;
import com.shendu.wms.service.InventoryImportListener;
import com.shendu.wms.service.InventoryImportService;
import com.shendu.wms.service.SysOperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.validation.Validator;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 库存Excel导入服务实现类
 * 处理库存导入核心业务逻辑
 */
@Service
public class InventoryImportServiceImpl implements InventoryImportService {

    @Autowired
    @Qualifier("springValidator")
    private Validator validator;
    @Autowired
    private RepositoryMapper repositoryMapper;
    @Autowired
    private LogicRepositoryMapper logicRepositoryMapper;
    @Autowired
    private StorageLocationMapper storageLocationMapper;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private RepositoryStorageMapper repositoryStorageMapper;
    @Autowired
    private LogicRepositoryStorageMapper logicRepositoryStorageMapper;
    @Autowired
    private LocationStorageMapper locationStorageMapper;
    @Autowired
    private LoggingMapper loggingMapper;
    @Autowired
    private SysOperationLogService sysOperationLogService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExcelImportResult<ExcelInventoryImportDTO> importInventory(MultipartFile file,
                                                                      Integer operatorId,
                                                                      String operatorName) {
        // 验证文件是否为空
        if (file.isEmpty()) {
            throw new IllegalArgumentException("导入文件不能为空");
        }

        // 验证文件格式
        String fileName = file.getOriginalFilename();
        if (fileName == null || (!fileName.endsWith(".xlsx") && !fileName.endsWith(".xls"))) {
            throw new IllegalArgumentException("请上传Excel格式的文件");
        }

        // 创建监听器
        InventoryImportListener listener = new InventoryImportListener(validator);

        try {
            // 1. 读取并解析Excel文件
            EasyExcel.read(file.getInputStream(), ExcelInventoryImportDTO.class, listener)
                    .sheet()
                    .doRead();

            ExcelImportResult<ExcelInventoryImportDTO> result = listener.getImportResult();
            List<ExcelInventoryImportDTO> successData = result.getSuccessData();

            if (successData.isEmpty()) {
                return result; // 没有有效数据，直接返回
            }

            // 2. 处理有效数据，更新库存
            processInventoryData(successData, operatorId, operatorName);

            // 3. 记录系统操作日志
            sysOperationLogService.recordLog(
                    operatorId,
                    operatorName,
                    "inventory",
                    "IMPORT",
                    "Excel导入库存数据，成功" + successData.size() + "条，失败" + result.getFailCount() + "条",
                    null,
                    null,
                    "SUCCESS",
                    "SUCCESS",
                    ""
            );

            return result;

        } catch (IOException e) {
            // 记录系统操作日志（失败）
            sysOperationLogService.recordLog(
                    operatorId,
                    operatorName,
                    "inventory",
                    "IMPORT",
                    "Excel导入库存数据失败",
                    null,
                    null,
                    "FAIL",
                    "文件读取错误：" + e.getMessage(),
                    ""
            );
            throw new RuntimeException("Excel文件读取失败：" + e.getMessage());
        }
    }

    /**
     * 处理库存数据，更新三级库存并记录日志
     */
    private void processInventoryData(List<ExcelInventoryImportDTO> dataList,
                                      Integer operatorId,
                                      String operatorName) {
        LocalDateTime now = LocalDateTime.now();

        Map<String, List<ExcelInventoryImportDTO>> repoCollect = dataList.stream().collect(Collectors.groupingBy(data ->
                data.getRepositoryId() + "@" + data.getSku()
        ));
        repoCollect.forEach((key, value) -> {
            ExcelInventoryImportDTO dto = value.get(0);
            int sum = value.stream().mapToInt(ExcelInventoryImportDTO::getChangeCount).sum();
            // 1. 验证基础数据
            Repository repository = validateRepository(dto.getRepositoryId());
            LogicRepository logicRepo = validateLogicRepository(repository.getId(), dto.getLogicRepositoryId());
            StorageLocation location = validateStorageLocation(repository.getId(), logicRepo.getId(), dto.getStorageLocationId());
            Product product = validateProduct(dto.getSku());
            // 2. 更新物理仓库库存
            updateRepositoryStorage(repository.getId(), dto.getSku(), sum, operatorId, operatorName, now);
            // 5. 记录库存变动流水到logging表
            recordInventoryLog(repository, null, null, dto, sum, operatorId, operatorName, now);
        });

        // 逻辑仓库
        Map<String, List<ExcelInventoryImportDTO>> logicCollect = dataList.stream().collect(Collectors.groupingBy(data ->
                data.getRepositoryId() + "@" + data.getLogicRepositoryId() + "@" + data.getSku()
        ));
        logicCollect.forEach((key, value) -> {
            ExcelInventoryImportDTO dto = value.get(0);
            int sum = value.stream().mapToInt(ExcelInventoryImportDTO::getChangeCount).sum();
            // 1. 验证基础数据
            Repository repository = validateRepository(dto.getRepositoryId());
            LogicRepository logicRepo = validateLogicRepository(repository.getId(), dto.getLogicRepositoryId());
            StorageLocation location = validateStorageLocation(repository.getId(), logicRepo.getId(), dto.getStorageLocationId());
            Product product = validateProduct(dto.getSku());
            // 3. 更新逻辑仓库库存
            updateLogicRepositoryStorage(repository.getId(), logicRepo.getId(), dto.getSku(), sum, operatorId, operatorName, now);
            // 5. 记录库存变动流水到logging表
            recordInventoryLog(repository, logicRepo, null, dto, sum, operatorId, operatorName, now);
        });

        // 库位库存
        Map<String, List<ExcelInventoryImportDTO>> locationCollect = dataList.stream().collect(Collectors.groupingBy(data ->
                data.getRepositoryId() + "@" + data.getLogicRepositoryId() + "@" + data.getStorageLocationId() + "@" + data.getSku()
        ));
        locationCollect.forEach((key, value) -> {
            ExcelInventoryImportDTO dto = value.get(0);
            int sum = value.stream().mapToInt(ExcelInventoryImportDTO::getChangeCount).sum();
            // 1. 验证基础数据
            Repository repository = validateRepository(dto.getRepositoryId());
            LogicRepository logicRepo = validateLogicRepository(repository.getId(), dto.getLogicRepositoryId());
            StorageLocation location = validateStorageLocation(repository.getId(), logicRepo.getId(), dto.getStorageLocationId());
            Product product = validateProduct(dto.getSku());
            // 4. 更新库位库存
            updateLocationStorage(repository.getId(), logicRepo.getId(), location.getId(), dto.getSku(),
                    sum, location.getPickingSerial(), operatorId, operatorName, now);
            // 5. 记录库存变动流水到logging表
            recordInventoryLog(repository, logicRepo, location, dto, sum, operatorId, operatorName, now);
        });

//        for (ExcelInventoryImportDTO dto : dataList) {
//            // 1. 验证基础数据
//            Repository repository = validateRepository(dto.getRepositoryId());
//            LogicRepository logicRepo = validateLogicRepository(repository.getId(), dto.getLogicRepositoryId());
//            StorageLocation location = validateStorageLocation(repository.getId(), logicRepo.getId(), dto.getStorageLocationId());
//            Product product = validateProduct(dto.getSku());
//
//            int changeCount = dto.getChangeCount();
//            Assert.isTrue(changeCount != 0, "变动数量不能为0，行号：" + dto.getRowNum());
//
//            // 2. 更新物理仓库库存
//            updateRepositoryStorage(repository.getId(), dto.getSku(), changeCount, operatorId, operatorName, now);
//
//            // 3. 更新逻辑仓库库存
//            updateLogicRepositoryStorage(repository.getId(), logicRepo.getId(), dto.getSku(), changeCount, operatorId, operatorName, now);
//
//            // 4. 更新库位库存
//            updateLocationStorage(repository.getId(), logicRepo.getId(), location.getId(), dto.getSku(),
//                    changeCount, location.getPickingSerial(), operatorId, operatorName, now);
//
//            // 5. 记录库存变动流水到logging表
//            recordInventoryLog(repository, logicRepo, location, dto, operatorId, operatorName, now);
//        }
    }

    /**
     * 验证物理仓库是否存在
     */
    private Repository validateRepository(Integer repositoryCode) {
        Repository repository = repositoryMapper.selectOne(
                new LambdaQueryWrapper<Repository>()
                        .eq(Repository::getId, repositoryCode)
                        .eq(Repository::getDeleted, 0)
        );
        Assert.notNull(repository, "物理仓库不存在：" + repositoryCode);
        return repository;
    }

    /**
     * 验证逻辑仓库是否存在且属于指定物理仓库
     */
    private LogicRepository validateLogicRepository(Integer repositoryId, Integer logicRepoCode) {
        LogicRepository logicRepo = logicRepositoryMapper.selectOne(
                new LambdaQueryWrapper<LogicRepository>()
                        .eq(LogicRepository::getRepositoryId, repositoryId)
                        .eq(LogicRepository::getId, logicRepoCode)
                        .eq(LogicRepository::getDeleted, 0)
        );
        Assert.notNull(logicRepo, "逻辑仓库不存在或不属于指定物理仓库：" + logicRepoCode);
        return logicRepo;
    }

    /**
     * 验证库位是否存在且关联正确
     */
    private StorageLocation validateStorageLocation(Integer repositoryId, Integer logicRepoId, Integer locationCode) {
        StorageLocation location = storageLocationMapper.selectOne(
                new LambdaQueryWrapper<StorageLocation>()
                        .eq(StorageLocation::getRepositoryId, repositoryId)
                        .eq(StorageLocation::getLogicRepositoryId, logicRepoId)
                        .eq(StorageLocation::getId, locationCode)
                        .eq(StorageLocation::getDeleted, 0)
        );
        Assert.notNull(location, "库位不存在或关联关系不正确：" + locationCode);
        return location;
    }

    /**
     * 验证商品是否存在
     */
    private Product validateProduct(String sku) {
        String[] skuParts = sku.split("#");
        Assert.isTrue(skuParts.length == 2, "SKU格式不正确，应为'产品编码#规格'：" + sku);

        Product product = productMapper.selectOne(
                new LambdaQueryWrapper<Product>()
                        .eq(Product::getProductCode, skuParts[0])
                        .eq(Product::getSpecification, skuParts[1])
                        .eq(Product::getDeleted, 0)
        );
        Assert.notNull(product, "商品不存在：" + sku);
//        Assert.isTrue(Objects.equals(product.getProductName(), productName),
//                "商品名称与SKU不匹配：" + productName + " vs " + sku);
        return product;
    }

    /**
     * 更新物理仓库库存
     */
    private void updateRepositoryStorage(Integer repositoryId, String sku, int changeCount,
                                         Integer operatorId, String operatorName, LocalDateTime now) {
        // 查询现有库存
        RepositoryStorage repoStorage = repositoryStorageMapper.selectOne(
                new LambdaQueryWrapper<RepositoryStorage>()
                        .eq(RepositoryStorage::getRepositoryId, repositoryId)
                        .eq(RepositoryStorage::getSku, sku)
        );

        if (repoStorage == null) {
            // 新增库存记录
            Assert.isTrue(changeCount > 0, "新增库存时变动数量必须为正数");

            repoStorage = new RepositoryStorage();
            repoStorage.setRepositoryId(repositoryId);
            repoStorage.setSku(sku);
            repoStorage.setProductCount(changeCount);
            repoStorage.setLockedCount(0);
            repoStorage.setCreateAt(now);
            repoStorage.setCreateBy(operatorName);
            repoStorage.setUpdateAt(now);
            repoStorage.setUpdateBy(operatorName);
            repositoryStorageMapper.insert(repoStorage);
        } else {
            // 更新现有库存
            int newCount = repoStorage.getProductCount() + changeCount;
            Assert.isTrue(newCount >= 0, "库存不能为负数");

            LambdaUpdateWrapper<RepositoryStorage> wrapper = new LambdaUpdateWrapper<RepositoryStorage>()
                    .eq(RepositoryStorage::getRepositoryId, repositoryId)
                    .eq(RepositoryStorage::getSku, sku)
                    .set(RepositoryStorage::getUpdateAt, now)
                    .set(RepositoryStorage::getUpdateBy, operatorName)
                    .set(RepositoryStorage::getProductCount, newCount);
            repositoryStorageMapper.update(wrapper);
        }
    }

    /**
     * 更新逻辑仓库库存
     */
    private void updateLogicRepositoryStorage(Integer repositoryId, Integer logicRepoId, String sku,
                                              int changeCount, Integer operatorId, String operatorName, LocalDateTime now) {
        // 查询现有库存
        LogicRepositoryStorage logicStorage = logicRepositoryStorageMapper.selectOne(
                new LambdaQueryWrapper<LogicRepositoryStorage>()
                        .eq(LogicRepositoryStorage::getLogicRepositoryId, logicRepoId)
                        .eq(LogicRepositoryStorage::getSku, sku)
        );

        if (logicStorage == null) {
            // 新增库存记录
            Assert.isTrue(changeCount > 0, "新增库存时变动数量必须为正数");

            logicStorage = new LogicRepositoryStorage();
            logicStorage.setRepositoryId(repositoryId);
            logicStorage.setLogicRepositoryId(logicRepoId);
            logicStorage.setSku(sku);
            logicStorage.setProductCount(changeCount);
            logicStorage.setLockedCount(0);
            logicStorage.setCreateAt(now);
            logicStorage.setCreateBy(operatorName);
            logicStorage.setUpdateAt(now);
            logicStorage.setUpdateBy(operatorName);
            logicRepositoryStorageMapper.insert(logicStorage);
        } else {
            // 更新现有库存
            int newCount = logicStorage.getProductCount() + changeCount;
            Assert.isTrue(newCount >= 0, "库存不能为负数");
            LambdaUpdateWrapper<LogicRepositoryStorage> wrapper = new LambdaUpdateWrapper<LogicRepositoryStorage>()
                    .eq(LogicRepositoryStorage::getLogicRepositoryId, logicRepoId)
                    .eq(LogicRepositoryStorage::getSku, sku)
                    .set(LogicRepositoryStorage::getUpdateAt, now)
                    .set(LogicRepositoryStorage::getUpdateBy, operatorName)
                    .set(LogicRepositoryStorage::getProductCount, newCount);

            logicRepositoryStorageMapper.update(wrapper);
        }
    }

    /**
     * 更新库位库存
     */
    private void updateLocationStorage(Integer repositoryId, Integer logicRepoId, Integer locationId,
                                       String sku, int changeCount, Integer pickingSerial,
                                       Integer operatorId, String operatorName, LocalDateTime now) {
        // 查询现有库存
        LocationStorage locationStorage = locationStorageMapper.selectOne(
                new LambdaQueryWrapper<LocationStorage>()
                        .eq(LocationStorage::getStorageLocationId, locationId)
                        .eq(LocationStorage::getSku, sku)
        );

        if (locationStorage == null) {
            // 新增库存记录
            Assert.isTrue(changeCount > 0, "新增库存时变动数量必须为正数");

            locationStorage = new LocationStorage();
            locationStorage.setRepositoryId(repositoryId);
            locationStorage.setLogicRepositoryId(logicRepoId);
            locationStorage.setStorageLocationId(locationId);
            locationStorage.setSku(sku);
            locationStorage.setProductCount(changeCount);
            locationStorage.setLockedCount(0);
            locationStorage.setPickingSerial(pickingSerial);
            locationStorage.setCreateAt(now);
            locationStorage.setCreateBy(operatorName);
            locationStorage.setUpdateAt(now);
            locationStorage.setUpdateBy(operatorName);
            locationStorageMapper.insert(locationStorage);
        } else {
            // 更新现有库存
            int newCount = locationStorage.getProductCount() + changeCount;
            Assert.isTrue(newCount >= 0, "库存不能为负数");

            LambdaUpdateWrapper<LocationStorage> wrapper = new LambdaUpdateWrapper<LocationStorage>()
                    .eq(LocationStorage::getStorageLocationId, locationId)
                    .eq(LocationStorage::getSku, sku)
                    .set(LocationStorage::getUpdateAt, now)
                    .set(LocationStorage::getUpdateBy, operatorName)
                    .set(LocationStorage::getProductCount, newCount);
            locationStorageMapper.update(wrapper);
        }
    }

    /**
     * 记录库存变动日志到logging表
     */
    private void recordInventoryLog(Repository repository, LogicRepository logicRepo,
                                    StorageLocation location, ExcelInventoryImportDTO dto, Integer sum,
                                    Integer operatorId, String operatorName, LocalDateTime now) {
        // 确定操作类型对应的数字编码
        Integer orderType = getOrderTypeByDesc(dto.getOperationType());

        Logging log = new Logging();
        log.setOrderCode(null); // 不关联具体单据
        log.setOrderType(orderType);
        log.setRepositoryId(repository.getId());
        log.setLogicRepositoryId(logicRepo == null? null: logicRepo.getId());
        log.setStorageLocationId(location == null? null: location.getId());
        log.setSku(dto.getSku());
        log.setOperatedStorageCount(sum);
        log.setResult(1); // 1-成功
        log.setRemark(dto.getRemark() != null ? dto.getRemark() : "Excel导入库存");
        log.setCreateAt(now);
        log.setCreateBy(operatorName);
        log.setUpdateAt(now);
        log.setUpdateBy(operatorName);

        loggingMapper.insert(log);
    }

    /**
     * 将操作类型描述转换为对应的数字编码
     * 对应logging表的order_type字段：1-入库，2-出库，3-移位，4-预配，5-预占
     */
    private Integer getOrderTypeByDesc(String operationType) {
        if (operationType.contains("入库") || operationType.contains("增加")) {
            return 1;
        } else if (operationType.contains("出库") || operationType.contains("减少") || operationType.contains("销售")) {
            return 2;
        } else if (operationType.contains("移位") || operationType.contains("移动")) {
            return 3;
        } else if (operationType.contains("预配")) {
            return 4;
        } else if (operationType.contains("预占")) {
            return 5;
        } else {
            // 默认按入库处理
            return 1;
        }
    }
}
