package com.seckill.mq.consumer.stream;

import org.springframework.cloud.stream.annotation.Input;
import org.springframework.messaging.SubscribableChannel;

public interface SeckillSink {

    String INPUT = "seckillInput";

    @Input(SeckillSink.INPUT)
    SubscribableChannel seckillInput();
}
