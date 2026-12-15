package com.dogigiri.dummyapi.client.logging;

import com.tosan.tools.logger.core.dto.HttpLogDto;
import com.tosan.tools.logger.core.dto.HttpLogDtoContext;
import com.dogigiri.dummyapi.client.dto.ApiError;

import java.lang.reflect.Type;
import java.util.function.Supplier;

public final class DtoLogging {

    private DtoLogging() {
    }

    public static HttpLogDto dto(Object request, Type responseType) {
        return HttpLogDto.of(request, responseType, ApiError.class, callerMethod());
    }

    public static <T> T call(HttpLogDto dto, Supplier<T> call) {
        return HttpLogDtoContext.call(dto, call);
    }

    private static String callerMethod() {
        return StackWalker.getInstance().walk(frames -> frames
                .filter(frame -> !DtoLogging.class.getName().equals(frame.getClassName()))
                .findFirst()
                .map(StackWalker.StackFrame::getMethodName)
                .orElse(null));
    }
}
