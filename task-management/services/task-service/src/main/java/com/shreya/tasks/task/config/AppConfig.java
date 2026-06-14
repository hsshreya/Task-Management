package com.shreya.tasks.task.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.*;
import java.util.List;

@Configuration
public class AppConfig {

    @Value("${app.rabbitmq.exchange:tasks.exchange}")
    private String exchange;

    @Value("${app.rabbitmq.queue:task.events}")
    private String queue;

    @Value("${app.rabbitmq.routing-key:task.event}")
    private String routingKey;

    @Bean public DirectExchange taskExchange()  { return new DirectExchange(exchange, true, false); }
    @Bean public Queue taskEventsQueue()         { return new Queue(queue, true); }

    @Bean
    public Binding binding(Queue taskEventsQueue, DirectExchange taskExchange) {
        return BindingBuilder.bind(taskEventsQueue).to(taskExchange).with(routingKey);
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory factory) {
        RabbitTemplate tpl = new RabbitTemplate(factory);
        tpl.setMessageConverter(messageConverter());
        return tpl;
    }

    @Bean
    public CorsConfigurationSource corsSource() {
        CorsConfiguration cfg = new CorsConfiguration();
        cfg.setAllowedOriginPatterns(List.of("*"));
        cfg.setAllowedMethods(List.of("GET","POST","PUT","DELETE","OPTIONS"));
        cfg.setAllowedHeaders(List.of("*"));
        UrlBasedCorsConfigurationSource src = new UrlBasedCorsConfigurationSource();
        src.registerCorsConfiguration("/**", cfg);
        return src;
    }
}
