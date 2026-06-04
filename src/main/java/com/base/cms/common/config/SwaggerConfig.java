package com.base.cms.common.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.HeaderParameter;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.tags.Tag;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("CMS API")
                        .description("CMS Application API Documentation")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Base Team")
                                .email("contact@base.com")
                                .url("https://base.com"))
                        .license(new License().name("Apache 2.0").url("http://springdoc.org"))
                )
                .tags(List.of(
                        new Tag().name("Authentication").description("Các API để xác thực người dùng")
                ))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new io.swagger.v3.oas.models.Components()
                        .addSecuritySchemes("bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .in(SecurityScheme.In.HEADER)
                                        .name("Authorization")
                        )
                )
                .externalDocs(new ExternalDocumentation()
                        .description("Base CMS Documentation")
                        .url("https://base.com/docs"));
    }

    /**
     * Tùy chỉnh OpenAPI để thêm header 'Accept-Language' vào tất cả các endpoints trên Swagger UI.
     * Điều này giúp cho việc kiểm thử quốc tế hóa dễ dàng hơn bằng cách tạo một dropdown với các ngôn ngữ
     * được hỗ trợ ('vi', 'en') và đặt giá trị mặc định là 'vi'.
     *
     * @return OperationCustomizer bean
     */
    @Bean
    public OperationCustomizer customGlobalHeaders() {
        return (operation, handlerMethod) -> {
            // Thêm header Accept-Language nếu nó chưa được định nghĩa cho operation
            if (operation.getParameters() == null || operation.getParameters().stream()
                    .noneMatch(p -> "Accept-Language".equalsIgnoreCase(p.getName()))) {
                operation.addParametersItem(
                        new HeaderParameter()
                                .name("Accept-Language")
                                .description("Ngôn ngữ ưu tiên cho phản hồi.")
                                .required(false)
                                .schema(new StringSchema()._enum(List.of("vi", "en"))._default("vi"))
                );
            }
            return operation;
        };
    }
}
