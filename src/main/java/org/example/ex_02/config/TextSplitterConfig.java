package org.example.ex_02.config;

import org.example.ex_02.splitter.MarkdownHeaderSplitter;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class TextSplitterConfig {
    @Bean(name = "refundProcedureSplitter")
    @Primary
    public TextSplitter refundProcedureSplitter() {
        return TokenTextSplitter.builder()
                .withChunkSize(500)
                .withMinChunkSizeChars(150)
                .withMinChunkLengthToEmbed(10)
                .withMaxNumChunks(1000)
                .withKeepSeparator(true)
                .build();
    }

    @Bean(name = "loyaltyPolicySplitter")
    public TextSplitter loyaltyPolicySplitter() {
        return new MarkdownHeaderSplitter(100);
    }
}
