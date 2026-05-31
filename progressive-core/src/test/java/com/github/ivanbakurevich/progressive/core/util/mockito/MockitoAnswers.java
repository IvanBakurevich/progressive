package com.github.ivanbakurevich.progressive.core.util.mockito;

import com.github.ivanbakurevich.progressive.core.entity.BaseEntity;
import lombok.experimental.UtilityClass;
import org.mockito.stubbing.Answer;

import java.util.concurrent.ThreadLocalRandom;

@UtilityClass
public class MockitoAnswers {

    public <T> Answer<T> identity() {
        return invocation -> invocation.getArgument(0);
    }
    public <T extends BaseEntity> Answer<T> returnWithId(Long id) {
        return invocation -> {
            T entity = invocation.getArgument(0);
            entity.setId(id);
            return entity;
        };
    }

    public <T extends BaseEntity> Answer<T> returnWithId() {
        long randomId = ThreadLocalRandom.current().nextLong(1, Long.MAX_VALUE);
        return returnWithId(randomId);
    }
}
