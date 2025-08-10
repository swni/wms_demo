package com.shendu.wms.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.support.JdbcTransactionManager;
import org.springframework.transaction.TransactionManager;

import javax.sql.DataSource;

/**
 * @author shaowei
 */
@Configuration
public class DataSourceConfig {

    @Bean("dataSourceTransactionManager")
    public TransactionManager dataSource(Environment environment, DataSource dataSource) {
        if (environment.getProperty("spring.dao.exceptiontranslation.enabled", Boolean.class, Boolean.TRUE)) {
            return new JdbcTransactionManager(dataSource);
        } else {
            return new DataSourceTransactionManager(dataSource);
        }
    }

//    @Bean(name = "SqlSessionFactory")
//    public SqlSessionFactory getSqlSessionFactory(DataSource dataSource)
//            throws Exception {
//        SqlSessionFactoryBean bean = new SqlSessionFactoryBean();
//        bean.setDataSource(dataSource);
//        bean.setMapperLocations(
//                new PathMatchingResourcePatternResolver().getResources("classpath*:/mapper/*.xml"));
//        bean.setTypeAliasesPackage("com.example.fetch.model");
//        return bean.getObject();
//    }

}

