package com.shendu.wms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shendu.wms.common.ErrorCode;
import com.shendu.wms.common.exception.BusinessException;
import com.shendu.wms.entity.Product;
import com.shendu.wms.mapper.ProductMapper;
import com.shendu.wms.service.ProductService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    @Override
    public Optional<Product> findByBarcode(String barcode) {
        return baseMapper.selectByBarcode(barcode);
    }

    @Override
    public Optional<Product> findBySku(String sku) {
        return baseMapper.selectBySku(sku);
    }

    @Override
    public IPage<Product> findPage(Page<Product> page,
                                   String productCode,
                                   String productName,
                                   String specification) {
        LambdaQueryWrapper<Product> queryWrapper = new LambdaQueryWrapper<Product>()
                .eq(StringUtils.isNoneBlank(productCode), Product::getProductCode, productCode)
                .eq(StringUtils.isNoneBlank(productName), Product::getProductName, productName)
                .eq(StringUtils.isNoneBlank(specification), Product::getSpecification, specification)
                .orderByAsc(Product::getId);
        return baseMapper.selectPage(page, queryWrapper);
    }

    @Transactional
    @Override
    public Product createProduct(Product product) {
        // 检查条码是否已存在
        if (findByBarcode(product.getBarcode()).isPresent()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "条码已存在");
        }

        // 检查SKU是否已存在
        String sku = product.getSku();
        if (findBySku(sku).isPresent()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "相同货号和规格的商品已存在");
        }

        save(product);
        return product;
    }

    @Transactional
    @Override
    public Product updateProduct(Product product) {
        if (product.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品ID不能为空");
        }

        // 检查商品是否存在
        Product existingProduct = getById(product.getId());
        if (existingProduct == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "商品不存在");
        }

        // 如果条码变更，检查新条码是否已存在
        if (!existingProduct.getBarcode().equals(product.getBarcode()) &&
                findByBarcode(product.getBarcode()).isPresent()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "条码已存在");
        }

        // 如果货号或规格变更，检查新SKU是否已存在
        String newSku = product.getSku();
        String oldSku = existingProduct.getSku();
        if (!oldSku.equals(newSku) && findBySku(newSku).isPresent()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "相同货号和规格的商品已存在");
        }

        updateById(product);
        return product;
    }

    @Transactional
    @Override
    public void deleteProduct(Long id) {
        if (id == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品ID不能为空");
        }

        Product product = getById(id);
        if (product == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "商品不存在");
        }

        // TODO: 检查是否有关联的库存记录，如果有则不允许删除或处理关联关系

        removeById(id);
    }
}
