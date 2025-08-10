package com.shendu.wms.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.pagination.dialects.PostgreDialect;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;

import java.time.LocalDateTime;

@Configuration
public class MyBatisPlusConfig {

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        PaginationInnerInterceptor pagination = new PaginationInnerInterceptor();
        pagination.setDbType(DbType.POSTGRE_SQL);
        pagination.setDialect(new PostgreDialect()); // 需引入对应数据库的方言实现
        interceptor.addInnerInterceptor(pagination);
        return interceptor;
    }

    @Bean
    public MetaObjectHandler metaObjectHandler() {
        return new MetaObjectHandler() {
            @Override
            public void insertFill(MetaObject metaObject) {
                // 填充创建时间和更新时间
                this.strictInsertFill(metaObject, "createAt", LocalDateTime.class, LocalDateTime.now());
                this.strictInsertFill(metaObject, "updateAt", LocalDateTime.class, LocalDateTime.now());

                // 这里可以根据实际情况设置创建人，例如从当前登录用户获取
                this.strictInsertFill(metaObject, "createBy", String.class, "system");
                this.strictInsertFill(metaObject, "updateBy", String.class, "system");
            }

            @Override
            public void updateFill(MetaObject metaObject) {
                // 填充更新时间
                this.strictUpdateFill(metaObject, "updateAt", LocalDateTime.class, LocalDateTime.now());

                // 这里可以根据实际情况设置更新人，例如从当前登录用户获取
                this.strictUpdateFill(metaObject, "updateBy", String.class, "system");
            }

            private String getCurrentUsername() {
//                try {
//                    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//                    if (authentication != null && authentication.isAuthenticated()) {
//                        return authentication.getName();
//                    }
//                } catch (Exception e) {
//                    // 忽略异常，可能是未登录状态
//                }
                return "system";
            }
        };
    }
}
