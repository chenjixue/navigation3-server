package com.example.navigation3.security.config;

import com.example.navigation3.mbg.model.UmsResource;
import com.example.navigation3.security.DynamicAuthorizationManager;
import com.example.navigation3.security.DynamicSecurityMetadataSource;
import com.example.navigation3.security.DynamicSecurityService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.security.authorization.AuthenticatedAuthorizationManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import com.example.navigation3.security.JwtAuthenticationTokenFilter;
import com.example.navigation3.security.UmsResourceService;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * SpringSecurity相关配置，仅用于配置SecurityFilterChain
 * Created by macro on 2019/11/5.
 */
@Configuration
@EnableWebSecurity
@EnableConfigurationProperties(IgnoreUrlsConfig.class)
public class SecurityConfig {

    @Bean
    public DynamicSecurityService dynamicSecurityService(UmsResourceService resourceService) {
        return new DynamicSecurityService() {
            @Override
            public Map<String, org.springframework.security.access.ConfigAttribute> loadDataSource() {
                Map<String, org.springframework.security.access.ConfigAttribute> map = new ConcurrentHashMap<>();
                List<UmsResource> resourceList = resourceService.listAll();
                for (UmsResource resource : resourceList) {
                    map.put(resource.getUrl(),
                            new org.springframework.security.access.SecurityConfig(resource.getId() + ":" + resource.getName()));
                }
                return map;
            }
        };
    }

    @Bean
    public DynamicSecurityMetadataSource dynamicSecurityMetadataSource(DynamicSecurityService dynamicSecurityService) {
        return new DynamicSecurityMetadataSource(dynamicSecurityService);
    }

    @Bean
    public DynamicAuthorizationManager dynamicAuthorizationManager(DynamicSecurityMetadataSource dynamicSecurityMetadataSource) {
        return new DynamicAuthorizationManager(dynamicSecurityMetadataSource);
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity httpSecurity,
                                    DynamicAuthorizationManager dynamicAuthorizationManager,
                                    IgnoreUrlsConfig ignoreUrlsConfig) throws Exception {
        httpSecurity.authorizeHttpRequests(registry -> {
                    //不需要保护的资源路径允许访问
                    for (String url : ignoreUrlsConfig.getUrls()) {
                        registry.requestMatchers(url).permitAll();
                    }
                    //允许跨域请求的OPTIONS请求
                    registry.requestMatchers(HttpMethod.OPTIONS).permitAll();
                    //任何请求需要身份认证
                })
                //任何请求需要身份认证
                .authorizeHttpRequests(registry -> registry.anyRequest()
                        //有动态权限配置时添加动态权限管理器
                        .access(dynamicAuthorizationManager == null ? AuthenticatedAuthorizationManager.authenticated() : dynamicAuthorizationManager)
                )
                //关闭跨站请求防护
                .csrf(AbstractHttpConfigurer::disable)
                //修改Session生成策略为无状态会话
                .sessionManagement(configurer -> configurer.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                //自定义权限拒绝处理类
//        .exceptionHandling(configurer -> configurer.accessDeniedHandler(restfulAccessDeniedHandler).authenticationEntryPoint(restAuthenticationEntryPoint))
                //自定义权限拦截器JWT过滤器
                .addFilterBefore(new JwtAuthenticationTokenFilter(), UsernamePasswordAuthenticationFilter.class);
        return httpSecurity.build();
    }

}
