package com.seckill.product.stream;

import org.springframework.cloud.stream.annotation.Output;
import org.springframework.messaging.MessageChannel;

public interface SeckillSource {

    String OUTPUT = "seckillOutput";

    @Output(SeckillSource.OUTPUT)
    MessageChannel seckillOutput();
}
