package com.petanjek.rag_example.rabbitmq.outbox;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface PublishToOutbox {

    String exchange();

    String routingKey();

    String payload();
}
