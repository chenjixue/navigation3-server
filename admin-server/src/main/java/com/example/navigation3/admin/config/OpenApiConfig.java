package com.example.navigation3.admin.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * OpenAPI / Swagger 文档配置。
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Navigation3 Admin API",
                version = "v1",
                description = "navigation3-admin 后台管理接口文档",
                contact = @Contact(name = "navigation3")
        )
)
@SecurityScheme(
        name = "BearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        in = SecuritySchemeIn.HEADER
)
public class OpenApiConfig implements WebMvcConfigurer {

    private static final String SECURITY_SCHEME_NAME = "BearerAuth";
    private static final String AUTHORIZATION_HEADER = "Authorization";

    @Bean
    public OpenAPI navigation3OpenAPI() {
        return new io.swagger.v3.oas.models.OpenAPI()
                .info(new io.swagger.v3.oas.models.info.Info()
                        .title("Navigation3 Admin API")
                        .version("v1")
                        .description("navigation3-admin 后台管理接口文档")
                        .contact(new io.swagger.v3.oas.models.info.Contact().name("navigation3")))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .components(new io.swagger.v3.oas.models.Components().addSecuritySchemes(
                        SECURITY_SCHEME_NAME,
                        new io.swagger.v3.oas.models.security.SecurityScheme()
                                .name(AUTHORIZATION_HEADER)
                                .type(io.swagger.v3.oas.models.security.SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                ));
    }

    @Bean
    public OperationCustomizer authorizationHeaderCustomizer() {
        return (Operation operation, HandlerMethod handlerMethod) -> {
            if ("login".equals(handlerMethod.getMethod().getName())) {
                operation.setSecurity(java.util.Collections.emptyList());
                return operation;
            }
            if (operation.getParameters() == null) {
                operation.setParameters(new java.util.ArrayList<>());
            }
            boolean hasAuthorizationHeader = operation.getParameters().stream()
                    .anyMatch(parameter -> AUTHORIZATION_HEADER.equalsIgnoreCase(parameter.getName()));
            if (!hasAuthorizationHeader) {
                operation.addParametersItem(new Parameter()
                        .in("header")
                        .name(AUTHORIZATION_HEADER)
                        .description("JWT请求头，格式：Bearer {token}")
                        .required(false)
                        .schema(new StringSchema()._default("Bearer "))
                        .example("Bearer "));
            }
            return operation;
        };
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/swagger-ui/").setViewName("redirect:/swagger-ui/index.html");
    }
}
