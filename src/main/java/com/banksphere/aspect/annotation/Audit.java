package com.banksphere.aspect.annotation;

import java.lang.annotation.*;

@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Audit {

    String action() default "";           // ex: "CREATE_TRANSFER", "UPDATE_PROFILE"
    String module() default "BANKING";
    String description() default "";
}