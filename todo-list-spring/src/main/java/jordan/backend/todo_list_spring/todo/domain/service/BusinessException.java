package jordan.backend.todo_list_spring.todo.domain.service;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException{
    private final int status;

    public BusinessException(String message, int status) {
        super(message);
        this.status = status;
    }

    public static BusinessException getInstance(String msg, int code){
        return new BusinessException(msg, code);
    }
}
