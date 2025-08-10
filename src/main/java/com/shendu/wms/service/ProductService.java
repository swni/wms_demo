package com.shendu.wms.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shendu.wms.entity.Product;

import java.util.Optional;

public interface ProductService extends IService<Product> {

    /**
     * 根据条码查询商品
     */
    Optional<Product> findByBarcode(String barcode);

    /**
     * 根据SKU查询商品
     */
    Optional<Product> findBySku(String sku);

    /**
     * 分页查询商品
     */
    IPage<Product> findPage(Page<Product> page,
                            String productCode,
                            String productName,
                            String specification);

    /**
     * 创建商品
     */
    Product createProduct(Product product);

    /**
     * 更新商品
     */
    Product updateProduct(Product product);

    /**
     * 删除商品
     */
    void deleteProduct(Long id);
}
