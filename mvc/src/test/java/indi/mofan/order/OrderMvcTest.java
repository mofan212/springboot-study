package indi.mofan.order;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionEvaluationReport;
import org.springframework.boot.autoconfigure.web.format.WebConversionService;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.boot.webmvc.autoconfigure.WebMvcAutoConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.format.support.DefaultFormattingConversionService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

/**
 * @author mofan
 * @date 2026/12/1 15:43
 */
class OrderMvcTest {

    private final WebApplicationContextRunner runner = new WebApplicationContextRunner()
            .withInitializer(new ConfigDataApplicationContextInitializer())
            .withUserConfiguration(OrderTestApplication.class);

    @TestConfiguration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    @Import({OrderController.class, OrderWebConfig.class})
    static class OrderTestApplication {
    }

    @TestConfiguration(proxyBeanMethods = false)
    @EnableWebMvc
    static class ExplicitMvc {
    }

    @Test
    void bootAppliesConfiguredDateFormatAndOrderConverter() {
        runner.run(context -> {
            assertThat(context).hasSingleBean(WebMvcAutoConfiguration.class);
            assertThat(context.getBean("mvcConversionService")).isExactlyInstanceOf(WebConversionService.class);
            var report = ConditionEvaluationReport.get(context.getBeanFactory());
            assertThat(report.getConditionAndOutcomesBySource().get(WebMvcAutoConfiguration.class.getName())
                    .isFullMatch()).isTrue();

            MockMvc mvc = webAppContextSetup(context).build();
            mvc.perform(get("/api/orders").param("status", "paid"))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("PAID"));
            mvc.perform(get("/api/orders").param("status", "paid").param("date", "20261130"))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("PAID"))
                    .andExpect(jsonPath("$.date").value("2026-11-30"));
        });
    }

    @Test
    void explicitMvcKeepsOrderConverterButLosesBootDateFormat() {
        runner.withUserConfiguration(ExplicitMvc.class).run(context -> {
            assertThat(context).doesNotHaveBean(WebMvcAutoConfiguration.class);
            assertThat(context.getBean("mvcConversionService"))
                    .isExactlyInstanceOf(DefaultFormattingConversionService.class);
            var report = ConditionEvaluationReport.get(context.getBeanFactory());
            assertThat(report.getConditionAndOutcomesBySource().get(WebMvcAutoConfiguration.class.getName()))
                    .anySatisfy(entry -> {
                        assertThat(entry.getOutcome().isMatch()).isFalse();
                        assertThat(entry.getOutcome().getMessage()).contains("WebMvcConfigurationSupport");
                    });

            MockMvc mvc = webAppContextSetup(context).build();
            mvc.perform(get("/api/orders").param("status", "paid"))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("PAID"));
            mvc.perform(get("/api/orders").param("status", "paid").param("date", "20261130"))
                    .andExpect(status().isBadRequest())
                    .andExpect(result -> assertThat(result.getResolvedException())
                            .isInstanceOfSatisfying(MethodArgumentTypeMismatchException.class,
                                    ex -> assertThat(ex.getName()).isEqualTo("date")));
        });
    }
}
