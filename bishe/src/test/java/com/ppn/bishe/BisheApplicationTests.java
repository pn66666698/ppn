package com.ppn.bishe;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;


@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class BisheApplicationTests {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Test
    public void testConnection() {
       String queueName = "simple.queue";
       String message = "hello, spring boot amqp";
       rabbitTemplate.convertAndSend(queueName,message);
    }

}
