package indi.mofan.order;

import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Locale;

/**
 * @author mofan
 * @date 2026/12/1 15:43
 */
@Configuration(proxyBeanMethods = false)
public class OrderWebConfig implements WebMvcConfigurer {

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(String.class, OrderStatus.class,
                value -> OrderStatus.valueOf(value.toUpperCase(Locale.ROOT)));
    }
}
