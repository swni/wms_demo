package com.shendu.wms.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shendu.wms.common.ErrorCode;
import com.shendu.wms.common.Result;
import com.shendu.wms.common.exception.BusinessException;
import com.shendu.wms.entity.Product;
import com.shendu.wms.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/products")
//@Api(tags = "商品管理")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping("/{id}")
    //@ApiOperation("根据ID获取商品信息")
    public Result<Product> getProductById(
             @PathVariable Long id) {
        Product product = productService.getById(id);
        if (product == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "商品不存在");
        }
        return Result.success(product);
    }

    @GetMapping("/barcode/{barcode}")
    //@ApiOperation("根据条码获取商品信息")
    public Result<Product> getProductByBarcode(
            @PathVariable String barcode) {
        Optional<Product> product = productService.findByBarcode(barcode);
        return product.map(Result::success)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "商品不存在"));
    }

    @GetMapping("/sku/{sku}")
    //@ApiOperation("根据SKU获取商品信息")
    public Result<Product> getProductBySku(
             @PathVariable String sku) {
        Optional<Product> product = productService.findBySku(sku);
        return product.map(Result::success)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "商品不存在"));
    }

    @GetMapping
    //@ApiOperation("分页查询商品列表")
    public Result<IPage<Product>> getProductPage(
             @RequestParam(defaultValue = "1") Integer pageNum,
             @RequestParam(defaultValue = "10") Integer pageSize,
             @RequestParam(required = false) String productCode,
             @RequestParam(required = false) String productName,
             @RequestParam(required = false) String specification) {

        Page<Product> page = new Page<>(pageNum, pageSize);
        IPage<Product> productPage = productService.findPage(page, productCode, productName, specification);
        return Result.success(productPage);
    }

    @PostMapping
    //@ApiOperation("创建新商品")
    public Result<Product> createProduct(
             @Validated @RequestBody Product product) {
        return Result.success(productService.createProduct(product));
    }

    @PutMapping
    //@ApiOperation("更新商品信息")
    public Result<Product> updateProduct(
            @Validated @RequestBody Product product) {
        return Result.success(productService.updateProduct(product));
    }

    @DeleteMapping("/{id}")
    //@ApiOperation("删除商品")
    public Result<?> deleteProduct(
            @PathVariable Long id) {
        productService.deleteProduct(id);
        return Result.success();
    }
}
