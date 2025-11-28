package com.example.demo.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    // 1) Exchange-ul de sync – vine din toate microserviciile
    @Bean
    public FanoutExchange syncExchange(@Value("${sync.exchange.name}") String name) {
        return new FanoutExchange(name, true, false);
    }

    // 2) Queue-ul pentru sync (USER, DEVICE, MAPPING)
    @Bean
    public Queue syncQueue(@Value("${sync.queue.name}") String name) {
        return new Queue(name, true);
    }

    @Bean
    public Binding syncBinding(Queue syncQueue, FanoutExchange syncExchange) {
        return BindingBuilder.bind(syncQueue).to(syncExchange);
    }

    // 3) Queue-ul pentru MeasurementMessage
    @Bean
    public Queue monitoringQueue(@Value("${monitoring.queue.name}") String name) {
        return new Queue(name, true);
    }

    // JSON converter
    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory cf, Jackson2JsonMessageConverter conv) {
        RabbitTemplate t = new RabbitTemplate(cf);
        t.setMessageConverter(conv);
        return t;
    }
}
