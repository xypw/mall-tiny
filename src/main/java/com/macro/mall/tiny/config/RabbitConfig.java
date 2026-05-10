package com.macro.mall.tiny.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    @Bean
    public TopicExchange loginLogExchange() {
        return new TopicExchange("exchange.login.log");
    }

    @Bean
    public Queue loginLogQueue() {
        return new Queue("login.log.queue", true); 
    }

    @Bean
    public Binding loginLogBinding(Queue loginLogQueue, TopicExchange loginLogExchange) {
        return BindingBuilder.bind(loginLogQueue).to(loginLogExchange).with("routing.log");
    }
}
