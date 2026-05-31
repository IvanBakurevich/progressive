package com.github.ivanbakurevich.progressive.core.annotation;


import com.github.ivanbakurevich.progressive.core.util.constants.SpringProfile;
import org.junit.jupiter.api.Tag;
import org.springframework.test.context.ActiveProfiles;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Tag("slice")
@Tag("integration")
@ActiveProfiles(SpringProfile.INTEGRATION_SLICE_TEST)
public @interface Slice {
}
