package gg.norisk.serverapi.packet.s2c;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface NrcPacket {
    String value() default "";
    String id() default "";
    String type() default "";
}
