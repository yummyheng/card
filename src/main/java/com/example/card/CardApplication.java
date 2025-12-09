package com.example.card;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.example.card.utils.DatabaseInitializer;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;

@EnableCaching
@SpringBootApplication
@MapperScan("com.example.card.repository")
public class CardApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(CardApplication.class, args);
        
        // 检查是否需要初始化数据库
        for (String arg : args) {
            if (arg.equals("--init-db")) {
                DatabaseInitializer initializer = context.getBean(DatabaseInitializer.class);
                initializer.initializeDatabase();
                context.close();
                return;
            }
        }
    }

    /**
     * MyBatis-Plus分页插件
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }

}