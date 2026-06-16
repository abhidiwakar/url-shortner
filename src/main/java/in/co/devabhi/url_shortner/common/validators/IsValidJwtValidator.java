package in.co.devabhi.url_shortner.common.validators;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import in.co.devabhi.url_shortner.common.annotations.IsValidJwt;
import in.co.devabhi.url_shortner.common.enums.JwtType;
import in.co.devabhi.url_shortner.common.services.JwtService;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class IsValidJwtValidator implements ConstraintValidator<IsValidJwt, String> {
    private final JwtService jwtService;
    private JwtType jwtType;
    private Logger logger = LoggerFactory.getLogger(IsValidJwtValidator.class);

    public IsValidJwtValidator(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    public void initialize(IsValidJwt constraintAnnotation) {
        this.jwtType = constraintAnnotation.jwtType();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (!jwtService.isTokenValid(value)) {
            logger.info("Jwt Token is not valid!");
            return false;
        }
        if (!jwtService.isTokenOfGivenJwtType(value, jwtType)) {
            logger.info("Jwt Token is not of give type: " + jwtType);
            return false;
        }

        return true;

    }

}
