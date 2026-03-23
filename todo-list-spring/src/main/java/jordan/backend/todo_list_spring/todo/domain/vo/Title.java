package jordan.backend.todo_list_spring.todo.domain.vo;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Title {
    private String title;

    public static Title fromPrimitives(String title){
        if (title==null){
            throw new NullPointerException("Title is required");
        }
        Title title1 = new Title();
        title1.setTitle(title);

        return title1;
    }
}
