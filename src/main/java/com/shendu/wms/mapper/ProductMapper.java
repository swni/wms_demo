package com.shendu.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shendu.wms.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Optional;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {

    Optional<Product> selectByBarcode(@Param("barcode") String barcode);

    Optional<Product> selectBySku(@Param("sku") String sku);

//    IPage<Product> selectPage(Page<Product> page,
//                              @Param("productCode") String productCode,
//                              @Param("productName") String productName,
//                              @Param("specification") String specification);
}
