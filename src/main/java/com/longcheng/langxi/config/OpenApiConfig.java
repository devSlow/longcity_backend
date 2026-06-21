package com.longcheng.langxi.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI longchengLangxiOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("龙城郎溪 API 文档")
                        .description("APP 和 Web 后台对接接口文档。返回格式统一为 Result: { code, message, data }。")
                        .version("0.1.0")
                        .license(new License().name("Internal")))
                .servers(Arrays.asList(
                        new Server()
                                .url("http://localhost:8088")
                                .description("本地开发环境"),
                        new Server()
                                .url("http://121.40.249.213:8088")
                                .description("生产环境")
                ));
    }
}
