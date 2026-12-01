package com.petanjek.rag_example.rabbitmq.outbox;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.context.expression.MethodBasedEvaluationContext;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Instant;

@Aspect
@Component
public class OutboxPublishAspect {

    private final OutboxMessageRepository outboxMessageRepository;
    private final ExpressionParser expressionParser = new SpelExpressionParser();
    private final ParameterNameDiscoverer parameterNameDiscoverer = new DefaultParameterNameDiscoverer();

    public OutboxPublishAspect(OutboxMessageRepository outboxMessageRepository) {
        this.outboxMessageRepository = outboxMessageRepository;
    }

    @Before("@annotation(publishToOutbox)")
    public void requireTransaction(JoinPoint joinPoint, PublishToOutbox publishToOutbox) {
        if (!TransactionSynchronizationManager.isActualTransactionActive()) {
            throw new IllegalStateException(joinPoint.getSignature().toShortString()
                    + " is annotated with @PublishToOutbox and must run inside a transaction");
        }
    }

    @AfterReturning(pointcut = "@annotation(publishToOutbox)", returning = "result")
    public void storeInOutbox(JoinPoint joinPoint, PublishToOutbox publishToOutbox, Object result) {
        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        MethodBasedEvaluationContext methodBasedEvaluationContext = new MethodBasedEvaluationContext(
                null, methodSignature.getMethod(), joinPoint.getArgs(), parameterNameDiscoverer);
        methodBasedEvaluationContext.setVariable("result", result);
        String payload = expressionParser.parseExpression(publishToOutbox.payload())
                .getValue(methodBasedEvaluationContext, String.class);
        if (payload == null) {
            throw new IllegalStateException("Outbox payload '" + publishToOutbox.payload() + "' evaluated to null for "
                    + methodSignature.toShortString());
        }

        outboxMessageRepository.save(new OutboxMessage(
                null, publishToOutbox.exchange(), publishToOutbox.routingKey(), payload, Instant.now()));
    }
}
