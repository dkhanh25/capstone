package com.eterate.support;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.eterate.job.InferenceDispatcher;
import com.eterate.job.ReminderDispatcher;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestInfrastructure.class)
@ExtendWith(ClockReset.class)
@MockitoBean(types = { InferenceDispatcher.class, ReminderDispatcher.class })
public @interface IntegrationTest {
}
