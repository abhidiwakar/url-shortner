package in.co.devabhi.url_shortner.common.annotations;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import in.co.devabhi.url_shortner.common.enums.JwtType;
import in.co.devabhi.url_shortner.common.validators.IsValidJwtValidator;
import jakarta.validation.Constraint;

@Target({ ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = IsValidJwtValidator.class)
@Documented
public @interface IsValidJwt {
    JwtType jwtType();

    String message() default "Invalid JWT Token!";

    Class<?>[] groups() default {};

    Class<?>[] payload() default {};
}
