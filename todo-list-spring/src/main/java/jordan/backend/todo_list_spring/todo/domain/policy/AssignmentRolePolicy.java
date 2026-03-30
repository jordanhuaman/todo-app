package jordan.backend.todo_list_spring.todo.domain.policy;

import jordan.backend.todo_list_spring.todo.domain.entity.AssignmentRole;

public final class AssignmentRolePolicy {

    public AssignmentRole apply(TeamRole teamRole, boolean isOwner) {
        if (isOwner) return AssignmentRole.OWNER;
        if (teamRole == TeamRole.MANAGER) return AssignmentRole.REVIEWER;
        if (teamRole == TeamRole.CONTRIBUTOR) return AssignmentRole.ASSIGNEE;
        return AssignmentRole.WATCHER;
    }
}
