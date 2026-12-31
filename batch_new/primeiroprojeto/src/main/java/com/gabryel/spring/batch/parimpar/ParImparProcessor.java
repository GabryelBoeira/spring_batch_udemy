package com.gabryel.spring.batch.parimpar;

import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.stereotype.Component;

// Processamento: transforma o número em um texto dizendo se é par ou ímpar.
@Component
public class ParImparProcessor implements ItemProcessor<Integer, String> {

    @Override
    public String process(Integer item) {
        return item % 2 == 0 ? "Item é Par: " + item : "Item é Impar " + item;
    }

}
