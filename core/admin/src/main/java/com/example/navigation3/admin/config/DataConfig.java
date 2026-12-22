package com.example.navigation3.admin.config;

import com.example.navigation3.admin.data.ResourceDataRepository;
import com.example.navigation3.admin.data.ResourceDataRepositoryImp;
import com.example.navigation3.admin.data.UserDataRepository;
import com.example.navigation3.admin.data.UserDataRepositoryImp;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis相关配置
 * Created by macro on 2019/4/8.
 */
@Configuration
public class DataConfig {
    @Bean
    public ResourceDataRepository resourceDataRepository() {
        return new ResourceDataRepositoryImp();
    }

    @Bean
    public UserDataRepository userDataRepository() {
        return new UserDataRepositoryImp();
    }
}