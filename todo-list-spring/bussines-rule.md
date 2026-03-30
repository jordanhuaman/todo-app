# TodoApp — Backend Architecture & Implementation Guide

> **Version:** 1.0.0  
> **Stack:** TypeScript · Node.js · Kafka · PostgreSQL · Redis · AWS  
> **Architecture:** Microservices · DDD · CQRS · Event Sourcing · SAGA  
> **Author:** Backend Architecture Team  
> **Last Updated:** 2026

---

## Table of Contents

1. [Project Overview](#1-project-overview)
2. [Architectural Principles](#2-architectural-principles)
3. [System Architecture](#3-system-architecture)
4. [Folder Structure](#4-folder-structure)
5. [Domain Layer](#5-domain-layer)
    - 5.1 [Value Objects](#51-value-objects)
    - 5.2 [Entities & Aggregates](#52-entities--aggregates)
    - 5.3 [Domain Events](#53-domain-events)
    - 5.4 [Specifications](#54-specifications)
    - 5.5 [Policies](#55-policies)
    - 5.6 [Domain Services](#56-domain-services)
    - 5.7 [Repository Interfaces](#57-repository-interfaces)
6. [Application Layer](#6-application-layer)
    - 6.1 [Commands & Handlers](#61-commands--handlers)
    - 6.2 [Queries & Handlers](#62-queries--handlers)
    - 6.3 [Application Services](#63-application-services)
7. [Infrastructure Layer](#7-infrastructure-layer)
    - 7.1 [Persistence](#71-persistence)
    - 7.2 [Messaging (Kafka)](#72-messaging-kafka)
    - 7.3 [Outbox Pattern](#73-outbox-pattern)
8. [Microservices](#8-microservices)
    - 8.1 [task-service](#81-task-service)
    - 8.2 [user-service](#82-user-service)
    - 8.3 [notification-service](#83-notification-service)
    - 8.4 [collaboration-service](#84-collaboration-service)
    - 8.5 [scheduler-service](#85-scheduler-service)
9. [Cross-Service Communication](#9-cross-service-communication)
    - 9.1 [Synchronous (gRPC)](#91-synchronous-grpc)
    - 9.2 [Asynchronous (Kafka Events)](#92-asynchronous-kafka-events)
    - 9.3 [User Snapshot Cache](#93-user-snapshot-cache)
10. [SAGA Patterns](#10-saga-patterns)
    - 10.1 [Choreography SAGA](#101-choreography-saga)
    - 10.2 [Orchestration SAGA](#102-orchestration-saga)
    - 10.3 [User Deletion SAGA](#103-user-deletion-saga)
11. [Kafka Streams & Event Processing](#11-kafka-streams--event-processing)
12. [AWS Services Integration](#12-aws-services-integration)
13. [API Layer](#13-api-layer)
14. [Observability](#14-observability)
15. [Error Handling Strategy](#15-error-handling-strategy)
16. [Testing Strategy](#16-testing-strategy)
17. [Environment Configuration](#17-environment-configuration)
18. [Glossary](#18-glossary)

---

## 1. Project Overview

TodoApp is a production-grade task management platform built to demonstrate and exercise advanced backend engineering patterns. The primary goal is not just to manage todos — it is to serve as a practical, real-world laboratory for distributed systems concepts including Domain-Driven Design (DDD), CQRS, Event Sourcing, the SAGA pattern, Kafka streams, and AWS cloud services.

The platform supports the following core capabilities:

- Creating and managing tasks with rich domain logic (priorities, statuses, subtasks, dependencies, recurrence).
- Assigning multiple users to a single task with role-based semantics (`OWNER`, `ASSIGNEE`, `REVIEWER`, `WATCHER`).
- Real-time notifications for assignment changes, overdue events, and completion.
- Collaborative team workspaces with fine-grained permissions.
- Full audit trail via event sourcing on the task aggregate.
- Scheduled reminders and recurring task generation.

Every service is **independently deployable**, communicates **asynchronously via Kafka** wherever possible, and owns its own **isolated database**. No service ever shares a database table with another — this is a strict architectural boundary.

---

## 2. Architectural Principles

Understanding *why* each pattern is used is as important as knowing *how* to implement it. Below are the guiding principles that every developer must internalize before writing a single line of code.

### 2.1 Domain-Driven Design (DDD)

DDD is the practice of modeling software around the language and logic of the business domain, not around technical concerns. The key idea is that the code should *speak the language of the business*. When a product manager says "a task can be blocked by another task," that concept (`blockedBy`) should appear in your domain model with that exact name — not as a foreign key on a join table called `task_prerequisites`.

The main building blocks used in this project are:

**Value Objects** are immutable, self-validating types that represent a concept with no distinct identity. A `Title` is a value object — two titles with the same string are the same thing. They validate themselves on construction, so invalid state is impossible to create.

**Entities** are objects with a distinct identity that persists over time. A `Task` is an entity — two tasks with different IDs are different things, even if all their fields are identical.

**Aggregates** are clusters of entities and value objects that are treated as a single unit for the purpose of data changes. The `Task` aggregate root is the only entry point for modifying the task and any of its child objects (assignments, subtasks). You never modify a subtask directly — you go through the `Task` aggregate.

**Domain Services** handle operations that span multiple aggregates or require external information that no single aggregate can self-contain (like counting how many active todos a user already has before creating a new one).

### 2.2 CQRS (Command Query Responsibility Segregation)

CQRS separates the model used to *change* data (the write side) from the model used to *read* data (the read side). This matters because the shape of data you need when writing (validate, enforce invariants, record events) is fundamentally different from the shape you need when reading (denormalized, joined, paginated for the UI).

In this project, every `task-service` operation is either a **Command** (mutates state, returns void or an ID) or a **Query** (returns data, never mutates). They are handled by separate handler classes and can point to separate databases — the write side uses PostgreSQL (strong consistency), and the read side uses a Redis-backed projection or a denormalized read model.

### 2.3 Event Sourcing

Instead of storing only the *current state* of a `Task`, the event store records every **event that ever happened** to it: `TodoCreated`, `TodoAssigned`, `TodoStatusChanged`, etc. The current state is derived by replaying these events in order. This gives you a complete audit log, the ability to rebuild read models from scratch, and a natural fit with the SAGA pattern.

For this project, full event sourcing is applied to the `Task` aggregate. Other aggregates may use simpler state-based persistence, but the task aggregate is the showcase.

### 2.4 The Outbox Pattern

Publishing a Kafka event and saving to the database are two separate I/O operations. If your service saves to the database successfully but then crashes before publishing the event, your system enters an inconsistent state — the database says the task was created, but no other service was notified.

The **Transactional Outbox** solves this: domain events are written to an `outbox` table *in the same database transaction* as the state change. A separate relay process reads the outbox and publishes to Kafka. This guarantees at-least-once delivery without distributed transactions.

### 2.5 Eventual Consistency

In a microservices architecture, strict consistency across service boundaries is often impossible or prohibitively expensive. This project embraces **eventual consistency** across services and **strong consistency** within a single service's database transaction.

When `user-service` publishes a `UserRenamed` event, the `task-service`'s local `user_snapshots` table will eventually reflect the new name — but there may be a window of milliseconds where it still shows the old one. This is acceptable, and developers must understand and document these consistency windows.

---

## 3. System Architecture

The system is composed of six independently deployable microservices, an API gateway, a Kafka cluster, and supporting AWS infrastructure.

```
┌─────────────────────────────────────────────────────────────────────┐
│                          Client Applications                         │
│                    (Web / Mobile / REST / WebSocket)                 │
└───────────────────────────────┬─────────────────────────────────────┘
                                │
┌───────────────────────────────▼─────────────────────────────────────┐
│                           API Gateway                                │
│              JWT validation · Rate limiting · Routing                │
└──┬──────────────┬──────────────┬───────────────┬─────────────────┬──┘
   │              │              │               │                 │
┌──▼───┐    ┌────▼────┐   ┌─────▼────┐   ┌─────▼──────┐  ┌──────▼─────┐
│task  │    │  user   │   │notifica- │   │collabora-  │  │scheduler   │
│svc   │    │  svc    │   │tion svc  │   │tion svc    │  │svc         │
└──┬───┘    └────┬────┘   └─────┬────┘   └─────┬──────┘  └──────┬─────┘
   │              │              │               │                 │
   └──────────────┴──────────────┴───────────────┴─────────────────┘
                                │
                    ┌───────────▼────────────┐
                    │      Kafka Cluster      │
                    │  topics · streams · DLQ │
                    └───────────┬────────────┘
                                │
          ┌─────────────────────┼───────────────────────┐
          │                     │                        │
    ┌─────▼──────┐      ┌───────▼──────┐       ┌───────▼──────┐
    │ PostgreSQL │      │    Redis      │       │  AWS Services │
    │ (per svc)  │      │(cache/events)│       │  S3·SQS·SNS   │
    └────────────┘      └──────────────┘       └──────────────┘
```

Each service has **its own PostgreSQL database instance**. There are no cross-service joins at the database level — ever. Data that needs to be shared is communicated via Kafka events and cached locally in a snapshot table.

---

## 4. Folder Structure

The monorepo uses a `packages/` structure where each microservice is a standalone Node.js application sharing common libraries via workspace packages.

```
todo-app/
│
├── packages/
│   │
│   ├── shared/                         # Shared kernel — no business logic
│   │   ├── domain/
│   │   │   ├── DomainEvent.ts          # Abstract base for all domain events
│   │   │   ├── AggregateRoot.ts        # Base class that manages domain events
│   │   │   └── Specification.ts        # Generic composable specification interface
│   │   ├── errors/
│   │   │   ├── DomainException.ts
│   │   │   └── ApplicationException.ts
│   │   └── types/
│   │       └── Result.ts               # Result<T, E> monad for error handling
│   │
│   ├── task-service/
│   │   ├── src/
│   │   │   ├── domain/
│   │   │   │   ├── model/
│   │   │   │   │   ├── Todo.ts                   # Aggregate root
│   │   │   │   │   ├── TodoStatus.ts             # Enum with behavior
│   │   │   │   │   ├── Assignment.ts             # Entity (child of aggregate)
│   │   │   │   │   └── vo/
│   │   │   │   │       ├── TodoId.ts
│   │   │   │   │       ├── Title.ts
│   │   │   │   │       ├── DueDate.ts
│   │   │   │   │       ├── Priority.ts
│   │   │   │   │       └── OwnerId.ts
│   │   │   │   ├── event/
│   │   │   │   │   ├── TodoCreatedEvent.ts
│   │   │   │   │   ├── TodoAssignedEvent.ts
│   │   │   │   │   ├── TodoCompletedEvent.ts
│   │   │   │   │   ├── TodoPriorityEscalatedEvent.ts
│   │   │   │   │   └── TodoDeletedEvent.ts
│   │   │   │   ├── policy/
│   │   │   │   │   ├── PriorityEscalationPolicy.ts
│   │   │   │   │   ├── AssignmentRolePolicy.ts
│   │   │   │   │   └── DueDateReminderPolicy.ts
│   │   │   │   ├── specification/
│   │   │   │   │   ├── OverdueTaskSpecification.ts
│   │   │   │   │   ├── MaxAssigneesSpecification.ts
│   │   │   │   │   └── TaskCanBeCompletedSpecification.ts
│   │   │   │   ├── service/
│   │   │   │   │   └── TodoDomainService.ts
│   │   │   │   └── repository/
│   │   │   │       └── TodoRepository.ts         # Interface only
│   │   │   │
│   │   │   ├── application/
│   │   │   │   ├── command/
│   │   │   │   │   ├── CreateTodo/
│   │   │   │   │   │   ├── CreateTodoCommand.ts
│   │   │   │   │   │   └── CreateTodoHandler.ts
│   │   │   │   │   ├── AssignUser/
│   │   │   │   │   │   ├── AssignUserCommand.ts
│   │   │   │   │   │   └── AssignUserHandler.ts
│   │   │   │   │   └── CompleteTodo/
│   │   │   │   │       ├── CompleteTodoCommand.ts
│   │   │   │   │       └── CompleteTodoHandler.ts
│   │   │   │   ├── query/
│   │   │   │   │   ├── GetTodoById/
│   │   │   │   │   │   ├── GetTodoByIdQuery.ts
│   │   │   │   │   │   └── GetTodoByIdHandler.ts
│   │   │   │   │   └── ListTodosByOwner/
│   │   │   │   │       ├── ListTodosByOwnerQuery.ts
│   │   │   │   │       └── ListTodosByOwnerHandler.ts
│   │   │   │   └── port/
│   │   │   │       ├── DomainEventPublisher.ts   # Interface
│   │   │   │       └── UserServicePort.ts        # Interface for gRPC client
│   │   │   │
│   │   │   └── infrastructure/
│   │   │       ├── persistence/
│   │   │       │   ├── PostgresTodoRepository.ts
│   │   │       │   ├── EventStore.ts
│   │   │       │   └── UserSnapshotRepository.ts
│   │   │       ├── messaging/
│   │   │       │   ├── KafkaEventPublisher.ts
│   │   │       │   ├── OutboxRelay.ts
│   │   │       │   └── consumers/
│   │   │       │       └── UserEventConsumer.ts
│   │   │       ├── grpc/
│   │   │       │   └── UserServiceGrpcClient.ts
│   │   │       └── http/
│   │   │           └── TaskController.ts
│   │   │
│   │   ├── test/
│   │   │   ├── unit/
│   │   │   ├── integration/
│   │   │   └── e2e/
│   │   ├── package.json
│   │   └── tsconfig.json
│   │
│   ├── user-service/                   # Same internal structure as task-service
│   ├── notification-service/
│   ├── collaboration-service/
│   └── scheduler-service/
│
├── infrastructure/
│   ├── terraform/                      # AWS infrastructure as code
│   ├── docker/
│   │   └── docker-compose.yml          # Local development environment
│   └── kafka/
│       └── topics.yml                  # Topic definitions
│
├── proto/                              # Shared gRPC proto definitions
│   ├── user.proto
│   └── task.proto
│
├── package.json                        # Workspace root
└── tsconfig.base.json
```

The separation between `domain/`, `application/`, and `infrastructure/` is not a suggestion — it is a hard architectural boundary enforced through TypeScript path aliases and linting rules. The domain layer must have **zero dependencies** on infrastructure or application code. If you find yourself importing from `infrastructure/` inside `domain/`, that is a design error.

---

## 5. Domain Layer

The domain layer is the heart of the application. It must contain only pure business logic and have zero awareness of databases, HTTP, Kafka, or any other infrastructure concern. It should be testable with zero mocks — just plain TypeScript objects.

### 5.1 Value Objects

Value objects are small, immutable, self-validating types. They are the first line of defense against invalid state entering your domain. Think of them as smart primitives — instead of passing `string` as a title and hoping callers validate it, you pass a `Title` that is *guaranteed* to be valid by the time it exists.

```typescript
// packages/task-service/src/domain/model/vo/TodoId.ts
import { randomUUID } from 'crypto';

export class TodoId {
  private constructor(public readonly value: string) {}

  static generate(): TodoId {
    return new TodoId(randomUUID());
  }

  static of(raw: string): TodoId {
    // A UUID is 36 characters with the standard format
    const uuidRegex = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;
    if (!uuidRegex.test(raw)) {
      throw new DomainException(`Invalid TodoId: "${raw}" is not a valid UUID.`);
    }
    return new TodoId(raw);
  }

  equals(other: TodoId): boolean {
    return this.value === other.value;
  }

  toString(): string {
    return this.value;
  }
}
```

```typescript
// packages/task-service/src/domain/model/vo/Title.ts
export class Title {
  public readonly value: string;

  // The constructor is public here but all validation happens inside it,
  // making it impossible to construct an invalid Title.
  constructor(raw: string) {
    if (!raw || raw.trim().length === 0) {
      throw new DomainException('Title cannot be empty.');
    }
    if (raw.trim().length > 255) {
      throw new DomainException('Title cannot exceed 255 characters.');
    }
    this.value = raw.trim();
  }

  equals(other: Title): boolean {
    return this.value === other.value;
  }
}
```

```typescript
// packages/task-service/src/domain/model/vo/DueDate.ts
export class DueDate {
  constructor(public readonly value: Date) {
    if (!value || !(value instanceof Date) || isNaN(value.getTime())) {
      throw new DomainException('DueDate must be a valid date.');
    }
  }

  isInThePast(): boolean {
    return this.value < new Date();
  }

  // Returns the number of whole days between now and the due date.
  // Positive means future, negative means past.
  daysFromNow(): number {
    const now = new Date();
    const diffMs = this.value.getTime() - now.getTime();
    return Math.floor(diffMs / (1000 * 60 * 60 * 24));
  }

  isSameDayAs(other: DueDate): boolean {
    return this.value.toDateString() === other.value.toDateString();
  }
}
```

```typescript
// packages/task-service/src/domain/model/vo/Priority.ts
export enum Priority {
  LOW = 'LOW',
  MEDIUM = 'MEDIUM',
  HIGH = 'HIGH',
  CRITICAL = 'CRITICAL',
}

// A namespace with the same name lets us attach utility functions
// to the enum without creating a separate class.
export namespace Priority {
  const order: Record<Priority, number> = {
    [Priority.LOW]: 0,
    [Priority.MEDIUM]: 1,
    [Priority.HIGH]: 2,
    [Priority.CRITICAL]: 3,
  };

  export function isHigherThan(a: Priority, b: Priority): boolean {
    return order[a] > order[b];
  }

  export function escalate(current: Priority): Priority {
    const levels = [Priority.LOW, Priority.MEDIUM, Priority.HIGH, Priority.CRITICAL];
    const idx = levels.indexOf(current);
    return levels[Math.min(idx + 1, levels.length - 1)];
  }
}
```

### 5.2 Entities & Aggregates

The `Todo` is the central aggregate root of the `task-service`. All modifications to the task or its children (assignments, subtasks) must go through this class. The aggregate enforces its own invariants and records domain events internally — it never publishes them itself.

Notice the `private constructor` pattern: the only way to create a `Todo` is through the `create()` static factory method or the `reconstitute()` method (used when loading from the event store). This makes it impossible to bypass the factory's validation.

```typescript
// packages/task-service/src/domain/model/Todo.ts
import { AggregateRoot } from '@todo-app/shared';
import { TodoId } from './vo/TodoId';
import { Title } from './vo/Title';
import { DueDate } from './vo/DueDate';
import { Priority } from './vo/Priority';
import { OwnerId } from './vo/OwnerId';
import { Assignment } from './Assignment';
import { TodoStatus } from './TodoStatus';
import { TodoCreatedEvent } from '../event/TodoCreatedEvent';
import { TodoPriorityEscalatedEvent } from '../event/TodoPriorityEscalatedEvent';
import { TodoCompletedEvent } from '../event/TodoCompletedEvent';
import { TodoAssignedEvent } from '../event/TodoAssignedEvent';
import { DomainException } from '@todo-app/shared';

export class Todo extends AggregateRoot {
  private _id: TodoId;
  private _ownerId: OwnerId;
  private _title: Title;
  private _priority: Priority;
  private _status: TodoStatus;
  private _dueDate: DueDate | null;
  private _assignments: Map<string, Assignment>; // keyed by userId string
  private _blockedByIds: Set<string>;            // TodoId values this task depends on
  private _subtaskIds: Set<string>;              // Child task IDs
  private _version: number;                      // Optimistic concurrency version

  private constructor() {
    super();
  }

  // ─── Factory: called when CREATING a new Todo ────────────────────────────
  // The domain service is responsible for resolving any external context
  // (e.g., active todo count) before calling this.
  static create(props: {
    id: TodoId;
    ownerId: OwnerId;
    title: Title;
    priority: Priority;
    dueDate: DueDate | null;
  }): Todo {
    const todo = new Todo();
    todo._id          = props.id;
    todo._ownerId     = props.ownerId;
    todo._title       = props.title;
    todo._priority    = props.priority;
    todo._status      = TodoStatus.BACKLOG;
    todo._dueDate     = props.dueDate;
    todo._assignments = new Map();
    todo._blockedByIds = new Set();
    todo._subtaskIds   = new Set();
    todo._version      = 0;

    // Record the event — do NOT publish it here.
    // The application handler will pull and publish it after saving.
    todo.recordEvent(
      new TodoCreatedEvent({
        todoId:   props.id.value,
        ownerId:  props.ownerId.value,
        title:    props.title.value,
        priority: props.priority,
        dueDate:  props.dueDate?.value ?? null,
      })
    );

    return todo;
  }

  // ─── Factory: called when LOADING from the event store ───────────────────
  // Replays events in order to rebuild current state.
  static reconstitute(events: DomainEvent[]): Todo {
    const todo = new Todo();
    todo._assignments  = new Map();
    todo._blockedByIds = new Set();
    todo._subtaskIds   = new Set();
    todo._version      = 0;

    for (const event of events) {
      todo.apply(event); // mutates state without recording
    }
    return todo;
  }

  // ─── Business methods ─────────────────────────────────────────────────────

  assignUser(userId: string, role: AssignmentRole): void {
    // Invariant: cannot assign to a closed task
    if (this._status.isTerminal()) {
      throw new DomainException('Cannot assign a user to a closed task.');
    }
    // Invariant: no duplicate assignments
    if (this._assignments.has(userId)) {
      throw new DomainException('User is already assigned to this task.');
    }
    // Invariant: max 10 assignees (the policy calculated this before calling us)
    if (this._assignments.size >= 10) {
      throw new DomainException('Task has reached the maximum of 10 assignees.');
    }

    const assignment = Assignment.create({ taskId: this._id, userId, role });
    this._assignments.set(userId, assignment);

    this.recordEvent(new TodoAssignedEvent({
      todoId: this._id.value,
      userId,
      role,
      assignedAt: new Date(),
    }));
  }

  escalatePriority(newPriority: Priority): void {
    if (!Priority.isHigherThan(newPriority, this._priority)) return;
    const oldPriority = this._priority;
    this._priority = newPriority;

    this.recordEvent(new TodoPriorityEscalatedEvent({
      todoId:      this._id.value,
      oldPriority,
      newPriority,
    }));
  }

  complete(): void {
    // The domain service checks TaskCanBeCompletedSpecification before calling this.
    this._status = TodoStatus.DONE;
    this.recordEvent(new TodoCompletedEvent({
      todoId:      this._id.value,
      ownerId:     this._ownerId.value,
      completedAt: new Date(),
    }));
  }

  // ─── Private event application (used by reconstitute) ───────────────────
  private apply(event: DomainEvent): void {
    switch (event.eventType) {
      case 'todo.created':
        this.applyTodoCreated(event as TodoCreatedEvent);
        break;
      case 'todo.assigned':
        this.applyTodoAssigned(event as TodoAssignedEvent);
        break;
      case 'todo.priority_escalated':
        this.applyPriorityEscalated(event as TodoPriorityEscalatedEvent);
        break;
      case 'todo.completed':
        this.applyTodoCompleted(event as TodoCompletedEvent);
        break;
    }
    this._version++;
  }

  private applyTodoCreated(e: TodoCreatedEvent): void {
    this._id       = TodoId.of(e.payload.todoId);
    this._ownerId  = new OwnerId(e.payload.ownerId);
    this._title    = new Title(e.payload.title);
    this._priority = e.payload.priority;
    this._status   = TodoStatus.BACKLOG;
    this._dueDate  = e.payload.dueDate ? new DueDate(new Date(e.payload.dueDate)) : null;
  }

  private applyTodoAssigned(e: TodoAssignedEvent): void {
    const assignment = Assignment.create({
      taskId: this._id,
      userId: e.payload.userId,
      role:   e.payload.role,
    });
    this._assignments.set(e.payload.userId, assignment);
  }

  private applyPriorityEscalated(e: TodoPriorityEscalatedEvent): void {
    this._priority = e.payload.newPriority;
  }

  private applyTodoCompleted(_e: TodoCompletedEvent): void {
    this._status = TodoStatus.DONE;
  }

  // ─── Getters ──────────────────────────────────────────────────────────────
  get id(): TodoId           { return this._id; }
  get ownerId(): OwnerId     { return this._ownerId; }
  get title(): Title         { return this._title; }
  get priority(): Priority   { return this._priority; }
  get status(): TodoStatus   { return this._status; }
  get dueDate(): DueDate | null { return this._dueDate; }
  get version(): number      { return this._version; }
  get assignments(): Assignment[] { return Array.from(this._assignments.values()); }
  get blockedByIds(): string[] { return Array.from(this._blockedByIds); }
}
```

```typescript
// packages/shared/src/domain/AggregateRoot.ts
import { DomainEvent } from './DomainEvent';

export abstract class AggregateRoot {
  private _domainEvents: DomainEvent[] = [];

  protected recordEvent(event: DomainEvent): void {
    this._domainEvents.push(event);
  }

  // Called by the application handler AFTER persisting.
  // Returns and clears the pending events.
  pullDomainEvents(): DomainEvent[] {
    const events = [...this._domainEvents];
    this._domainEvents = [];
    return events;
  }

  get hasPendingEvents(): boolean {
    return this._domainEvents.length > 0;
  }
}
```

```typescript
// packages/task-service/src/domain/model/TodoStatus.ts
export enum TodoStatus {
  BACKLOG      = 'BACKLOG',
  IN_PROGRESS  = 'IN_PROGRESS',
  IN_REVIEW    = 'IN_REVIEW',
  DONE         = 'DONE',
  CANCELLED    = 'CANCELLED',
}

export namespace TodoStatus {
  // Terminal states are final — no transitions are allowed out of them.
  export function isTerminal(status: TodoStatus): boolean {
    return status === TodoStatus.DONE || status === TodoStatus.CANCELLED;
  }

  // Defines which transitions are legally allowed.
  const transitions: Record<TodoStatus, TodoStatus[]> = {
    [TodoStatus.BACKLOG]:     [TodoStatus.IN_PROGRESS, TodoStatus.CANCELLED],
    [TodoStatus.IN_PROGRESS]: [TodoStatus.IN_REVIEW, TodoStatus.DONE, TodoStatus.CANCELLED],
    [TodoStatus.IN_REVIEW]:   [TodoStatus.IN_PROGRESS, TodoStatus.DONE, TodoStatus.CANCELLED],
    [TodoStatus.DONE]:        [],
    [TodoStatus.CANCELLED]:   [],
  };

  export function canTransitionTo(from: TodoStatus, to: TodoStatus): boolean {
    return transitions[from].includes(to);
  }
}
```

### 5.3 Domain Events

Domain events are immutable records of something that happened in the domain. They are named in the past tense and carry a snapshot of the relevant state at the moment of occurrence. They must never reference mutable objects.

```typescript
// packages/shared/src/domain/DomainEvent.ts
export abstract class DomainEvent {
  public readonly eventId: string;
  public readonly eventType: string;
  public readonly occurredOn: Date;
  public readonly aggregateId: string;

  constructor(eventType: string, aggregateId: string) {
    this.eventId     = randomUUID();
    this.eventType   = eventType;
    this.occurredOn  = new Date();
    this.aggregateId = aggregateId;
  }
}
```

```typescript
// packages/task-service/src/domain/event/TodoCreatedEvent.ts
import { DomainEvent } from '@todo-app/shared';

export interface TodoCreatedPayload {
  todoId:   string;
  ownerId:  string;
  title:    string;
  priority: string;
  dueDate:  Date | null;
}

export class TodoCreatedEvent extends DomainEvent {
  constructor(public readonly payload: TodoCreatedPayload) {
    // 'todo.created' becomes the Kafka message key and event discriminator
    super('todo.created', payload.todoId);
  }
}
```

```typescript
// packages/task-service/src/domain/event/TodoAssignedEvent.ts
import { DomainEvent } from '@todo-app/shared';

export interface TodoAssignedPayload {
  todoId:     string;
  userId:     string;
  role:       string;
  assignedAt: Date;
}

export class TodoAssignedEvent extends DomainEvent {
  constructor(public readonly payload: TodoAssignedPayload) {
    super('todo.assigned', payload.todoId);
  }
}
```

Every domain event **must** include a payload interface. This makes the event self-documenting and enables type-safe consumers.

**Full list of domain events for `task-service`:**

| Event Type | Trigger | Key Payload Fields |
|---|---|---|
| `todo.created` | New task created | `todoId`, `ownerId`, `title`, `priority` |
| `todo.assigned` | User assigned to task | `todoId`, `userId`, `role` |
| `todo.unassigned` | User removed from task | `todoId`, `userId`, `reason` |
| `todo.status_changed` | Status transition | `todoId`, `from`, `to` |
| `todo.priority_escalated` | Priority bumped | `todoId`, `oldPriority`, `newPriority` |
| `todo.completed` | Task marked done | `todoId`, `ownerId`, `completedAt` |
| `todo.deleted` | Task soft-deleted | `todoId`, `deletedBy` |
| `todo.due_date_changed` | Due date updated | `todoId`, `oldDueDate`, `newDueDate` |
| `todo.blocked` | Task dependency added | `todoId`, `blockedByTodoId` |
| `todo.unblocked` | Task dependency removed | `todoId`, `unblockedFromTodoId` |

### 5.4 Specifications

Specifications encapsulate a single, reusable business predicate. They answer a yes/no question about a domain object and can be combined using `and()`, `or()`, and `not()` to form composite rules.

```typescript
// packages/shared/src/domain/Specification.ts
export interface Specification<T> {
  isSatisfiedBy(candidate: T): boolean;
  and(other: Specification<T>): Specification<T>;
  or(other: Specification<T>): Specification<T>;
  not(): Specification<T>;
}

// Abstract base handles the combinators so concrete specs only implement isSatisfiedBy.
export abstract class AbstractSpecification<T> implements Specification<T> {
  abstract isSatisfiedBy(candidate: T): boolean;

  and(other: Specification<T>): Specification<T> {
    return new AndSpecification(this, other);
  }

  or(other: Specification<T>): Specification<T> {
    return new OrSpecification(this, other);
  }

  not(): Specification<T> {
    return new NotSpecification(this);
  }
}

class AndSpecification<T> extends AbstractSpecification<T> {
  constructor(
    private readonly left: Specification<T>,
    private readonly right: Specification<T>
  ) { super(); }

  isSatisfiedBy(candidate: T): boolean {
    return this.left.isSatisfiedBy(candidate) && this.right.isSatisfiedBy(candidate);
  }
}

class OrSpecification<T> extends AbstractSpecification<T> {
  constructor(
    private readonly left: Specification<T>,
    private readonly right: Specification<T>
  ) { super(); }

  isSatisfiedBy(candidate: T): boolean {
    return this.left.isSatisfiedBy(candidate) || this.right.isSatisfiedBy(candidate);
  }
}

class NotSpecification<T> extends AbstractSpecification<T> {
  constructor(private readonly inner: Specification<T>) { super(); }

  isSatisfiedBy(candidate: T): boolean {
    return !this.inner.isSatisfiedBy(candidate);
  }
}
```

```typescript
// packages/task-service/src/domain/specification/OverdueTaskSpecification.ts
import { AbstractSpecification } from '@todo-app/shared';
import { Todo } from '../model/Todo';
import { TodoStatus } from '../model/TodoStatus';

export class OverdueTaskSpecification extends AbstractSpecification<Todo> {
  isSatisfiedBy(todo: Todo): boolean {
    return (
      todo.dueDate !== null &&
      todo.dueDate.isInThePast() &&
      !TodoStatus.isTerminal(todo.status)
    );
  }
}
```

```typescript
// packages/task-service/src/domain/specification/TaskCanBeCompletedSpecification.ts
import { AbstractSpecification } from '@todo-app/shared';
import { Todo } from '../model/Todo';
import { TodoStatus } from '../model/TodoStatus';

export class TaskCanBeCompletedSpecification extends AbstractSpecification<Todo> {
  isSatisfiedBy(todo: Todo): boolean {
    const hasAtLeastOneAssignee = todo.assignments.length > 0;
    const hasNoBlockingDependencies = todo.blockedByIds.length === 0;
    const isInProgress = todo.status === TodoStatus.IN_PROGRESS || 
                         todo.status === TodoStatus.IN_REVIEW;
    return hasAtLeastOneAssignee && hasNoBlockingDependencies && isInProgress;
  }
}
```

```typescript
// packages/task-service/src/domain/specification/MaxAssigneesSpecification.ts
import { AbstractSpecification } from '@todo-app/shared';
import { Todo } from '../model/Todo';

export class MaxAssigneesSpecification extends AbstractSpecification<Todo> {
  constructor(private readonly maxAllowed: number = 10) { super(); }

  isSatisfiedBy(todo: Todo): boolean {
    return todo.assignments.length < this.maxAllowed;
  }
}
```

**Composing specifications in the domain service:**

```typescript
// Using the .and() combinator to build a composite rule
const eligibleForEscalation = new OverdueTaskSpecification()
  .and(new MaxAssigneesSpecification().not()); // overdue AND fully assigned

const readyToBeClaimed = new OverdueTaskSpecification().not()
  .and(/* has no assignees spec */);
```

### 5.5 Policies

Policies are small, focused business algorithms. Unlike specifications (which answer a binary question), a policy computes a *value* or *decision*. Each policy class does exactly one thing and has no dependencies on repositories or external services.

```typescript
// packages/task-service/src/domain/policy/PriorityEscalationPolicy.ts
import { Priority } from '../model/vo/Priority';

// Given how many days overdue a task is, what priority should it be?
// This algorithm belongs to the domain — it is a business rule, not a technical one.
export class PriorityEscalationPolicy {
  apply(current: Priority, daysOverdue: number): Priority {
    if (daysOverdue >= 7)  return Priority.CRITICAL;
    if (daysOverdue >= 3)  return Priority.HIGH;
    if (daysOverdue >= 1)  return Priority.MEDIUM;
    return current; // Not yet severe enough to escalate
  }
}
```

```typescript
// packages/task-service/src/domain/policy/AssignmentRolePolicy.ts
import { AssignmentRole } from '../model/Assignment';

export enum TeamRole {
  MANAGER     = 'MANAGER',
  CONTRIBUTOR = 'CONTRIBUTOR',
  VIEWER      = 'VIEWER',
}

// Given a user's team role and whether they created the task,
// what assignment role should they receive?
export class AssignmentRolePolicy {
  apply(teamRole: TeamRole, isOwner: boolean): AssignmentRole {
    if (isOwner)                        return AssignmentRole.OWNER;
    if (teamRole === TeamRole.MANAGER)  return AssignmentRole.REVIEWER;
    if (teamRole === TeamRole.CONTRIBUTOR) return AssignmentRole.ASSIGNEE;
    return AssignmentRole.WATCHER;
  }
}
```

```typescript
// packages/task-service/src/domain/policy/DueDateReminderPolicy.ts
import { Priority } from '../model/vo/Priority';

// Given a task's priority, how many days before the due date
// should we schedule a reminder notification?
export class DueDateReminderPolicy {
  daysBeforeReminder(priority: Priority): number {
    switch (priority) {
      case Priority.CRITICAL: return 3;
      case Priority.HIGH:     return 2;
      case Priority.MEDIUM:   return 1;
      case Priority.LOW:      return 0; // No reminder for low-priority tasks
    }
  }
}
```

### 5.6 Domain Services

The domain service is the orchestrator of the domain layer. It is needed when an operation involves multiple aggregates, or when it requires external information (from a repository) that no single aggregate can fetch itself. It uses specifications to evaluate conditions and policies to make decisions, then delegates state changes to the aggregate.

```typescript
// packages/task-service/src/domain/service/TodoDomainService.ts
import { TodoRepository } from '../repository/TodoRepository';
import { Todo } from '../model/Todo';
import { TodoId } from '../model/vo/TodoId';
import { OwnerId } from '../model/vo/OwnerId';
import { Title } from '../model/vo/Title';
import { DueDate } from '../model/vo/DueDate';
import { Priority } from '../model/vo/Priority';
import { OverdueTaskSpecification } from '../specification/OverdueTaskSpecification';
import { TaskCanBeCompletedSpecification } from '../specification/TaskCanBeCompletedSpecification';
import { PriorityEscalationPolicy } from '../policy/PriorityEscalationPolicy';
import { DueDateReminderPolicy } from '../policy/DueDateReminderPolicy';
import { DomainException } from '@todo-app/shared';

export class TodoDomainService {
  // Specifications — answer "does this todo satisfy X?"
  private readonly overdueSpec       = new OverdueTaskSpecification();
  private readonly canCompleteSpec   = new TaskCanBeCompletedSpecification();

  // Policies — compute a decision value given a situation
  private readonly escalationPolicy  = new PriorityEscalationPolicy();
  private readonly reminderPolicy    = new DueDateReminderPolicy();

  constructor(private readonly todoRepository: TodoRepository) {}

  // ── Create ────────────────────────────────────────────────────────────────
  // The domain service resolves external context (active todo count) that
  // the aggregate cannot fetch on its own, then delegates to the factory.
  async createTodo(props: {
    ownerId:  OwnerId;
    title:    Title;
    priority: Priority;
    dueDate:  DueDate | null;
  }): Promise<Todo> {
    // External context check — cannot live in the aggregate
    const activeCount = await this.todoRepository.countActiveByOwner(props.ownerId);
    if (activeCount >= 100) {
      throw new DomainException(
        'Cannot create todo: user has reached the limit of 100 active tasks.'
      );
    }

    return Todo.create({
      id: TodoId.generate(),
      ...props,
    });
  }

  // ── Escalate overdue tasks ────────────────────────────────────────────────
  // Called by the scheduler service on a schedule. Takes a batch of todos,
  // filters them using the specification, applies the escalation policy,
  // and tells each affected aggregate to record its own event.
  escalateOverdueTodos(todos: Todo[]): Todo[] {
    return todos
      .filter(todo => this.overdueSpec.isSatisfiedBy(todo))
      .filter(todo => {
        const daysOverdue = Math.abs(todo.dueDate!.daysFromNow());
        const newPriority = this.escalationPolicy.apply(todo.priority, daysOverdue);
        // Only include in result if the priority actually changes
        if (Priority.isHigherThan(newPriority, todo.priority)) {
          todo.escalatePriority(newPriority);
          return true;
        }
        return false;
      });
  }

  // ── Complete a task ───────────────────────────────────────────────────────
  async completeTodo(todo: Todo): Promise<void> {
    if (!this.canCompleteSpec.isSatisfiedBy(todo)) {
      throw new DomainException(
        'Todo cannot be completed: ensure it is in progress, has at least one assignee, and has no blocking dependencies.'
      );
    }
    todo.complete();
  }

  // ── Calculate reminder date ───────────────────────────────────────────────
  calculateReminderDate(todo: Todo): Date | null {
    if (!todo.dueDate) return null;
    const daysBefore = this.reminderPolicy.daysBeforeReminder(todo.priority);
    if (daysBefore === 0) return null;

    const reminderDate = new Date(todo.dueDate.value);
    reminderDate.setDate(reminderDate.getDate() - daysBefore);
    return reminderDate;
  }
}
```

### 5.7 Repository Interfaces

Repository interfaces are defined in the domain layer. They define *what* persistence operations are needed, but have no knowledge of *how* they are performed. The implementation lives in the infrastructure layer.

```typescript
// packages/task-service/src/domain/repository/TodoRepository.ts
import { Todo } from '../model/Todo';
import { TodoId } from '../model/vo/TodoId';
import { OwnerId } from '../model/vo/OwnerId';

export interface TodoRepository {
  save(todo: Todo): Promise<void>;
  findById(id: TodoId): Promise<Todo | null>;
  findAllByOwner(ownerId: OwnerId): Promise<Todo[]>;
  countActiveByOwner(ownerId: OwnerId): Promise<number>;
  // Returns todos whose due date has passed and that are not yet terminal
  findAllOverdue(): Promise<Todo[]>;
  delete(id: TodoId): Promise<void>;
}
```

---

## 6. Application Layer

The application layer orchestrates use cases. It receives commands or queries, calls the domain layer to do the work, persists results, and publishes events. It has no business logic of its own — if you find yourself writing `if` statements that express business rules here, they belong in the domain layer.

### 6.1 Commands & Handlers

Each command is a plain data object describing the *intent* of a user action. Each handler executes exactly one command.

```typescript
// packages/task-service/src/application/command/CreateTodo/CreateTodoCommand.ts

// Commands carry primitive types — no domain objects.
// They arrive from the HTTP controller and must be serializable.
export interface CreateTodoCommand {
  requestId: string;        // For idempotency
  ownerId:   string;
  title:     string;
  priority:  string;
  dueDate?:  string;        // ISO 8601 string, optional
}
```

```typescript
// packages/task-service/src/application/command/CreateTodo/CreateTodoHandler.ts
import { TodoRepository }      from '../../../domain/repository/TodoRepository';
import { TodoDomainService }   from '../../../domain/service/TodoDomainService';
import { DomainEventPublisher } from '../../port/DomainEventPublisher';
import { Title }    from '../../../domain/model/vo/Title';
import { OwnerId }  from '../../../domain/model/vo/OwnerId';
import { DueDate }  from '../../../domain/model/vo/DueDate';
import { Priority } from '../../../domain/model/vo/Priority';
import { CreateTodoCommand } from './CreateTodoCommand';

export class CreateTodoHandler {
  constructor(
    private readonly domainService:     TodoDomainService,
    private readonly todoRepository:    TodoRepository,
    private readonly eventPublisher:    DomainEventPublisher,
  ) {}

  async handle(command: CreateTodoCommand): Promise<string> {
    // Step 1: Translate primitives into domain Value Objects.
    // This is where input validation happens — the VOs throw DomainException
    // if anything is invalid. No separate validation library needed.
    const ownerId  = new OwnerId(command.ownerId);
    const title    = new Title(command.title);
    const priority = command.priority as Priority;
    const dueDate  = command.dueDate
      ? new DueDate(new Date(command.dueDate))
      : null;

    // Step 2: Delegate to domain service — all business logic lives there.
    const todo = await this.domainService.createTodo({
      ownerId, title, priority, dueDate,
    });

    // Step 3: Persist. The repository implementation handles the transaction.
    await this.todoRepository.save(todo);

    // Step 4: Pull events from the aggregate and publish them.
    // This happens AFTER a successful save — the outbox pattern guarantees
    // at-least-once delivery even if the process crashes here.
    const events = todo.pullDomainEvents();
    await this.eventPublisher.publishAll(events);

    return todo.id.value;
  }
}
```

```typescript
// packages/task-service/src/application/port/DomainEventPublisher.ts
import { DomainEvent } from '@todo-app/shared';

// This interface is defined in the application layer (not infrastructure).
// The infrastructure provides the Kafka implementation.
// This keeps the application layer decoupled from Kafka specifics.
export interface DomainEventPublisher {
  publish(event: DomainEvent): Promise<void>;
  publishAll(events: DomainEvent[]): Promise<void>;
}
```

### 6.2 Queries & Handlers

Queries bypass the domain layer entirely and go straight to a read-optimized store. They return DTOs (Data Transfer Objects), not domain objects.

```typescript
// packages/task-service/src/application/query/GetTodoById/GetTodoByIdQuery.ts
export interface GetTodoByIdQuery {
  todoId:      string;
  requesterId: string; // Used for authorization — requester must be owner or assignee
}
```

```typescript
// packages/task-service/src/application/query/GetTodoById/GetTodoByIdHandler.ts
import { TodoReadRepository } from '../../port/TodoReadRepository';
import { GetTodoByIdQuery }   from './GetTodoByIdQuery';
import { TodoDetailDto }      from './TodoDetailDto';
import { ApplicationException } from '@todo-app/shared';

export class GetTodoByIdHandler {
  constructor(private readonly readRepo: TodoReadRepository) {}

  async handle(query: GetTodoByIdQuery): Promise<TodoDetailDto> {
    // Queries go to the read model — a denormalized, pre-joined view.
    // The read model already includes the user snapshot data (name, avatar)
    // so we never call user-service at query time.
    const dto = await this.readRepo.findDetailById(query.todoId);

    if (!dto) {
      throw new ApplicationException(`Todo with id ${query.todoId} was not found.`, 404);
    }

    // Authorization check at the application layer
    const isAuthorized =
      dto.ownerId === query.requesterId ||
      dto.assignees.some(a => a.userId === query.requesterId);

    if (!isAuthorized) {
      throw new ApplicationException('Access denied.', 403);
    }

    return dto;
  }
}
```

```typescript
// packages/task-service/src/application/query/GetTodoById/TodoDetailDto.ts

// DTOs are plain objects — no domain logic, no methods, no validation.
// They represent exactly the shape that the API response will have.
export interface AssigneeDto {
  userId:   string;
  name:     string;   // From user_snapshots — no runtime call needed
  avatar:   string | null;
  role:     string;
}

export interface TodoDetailDto {
  id:         string;
  ownerId:    string;
  ownerName:  string;
  title:      string;
  status:     string;
  priority:   string;
  dueDate:    string | null;
  assignees:  AssigneeDto[];
  blockedBy:  string[];
  createdAt:  string;
  updatedAt:  string;
}
```

---

## 7. Infrastructure Layer

The infrastructure layer contains all the technical implementations: database adapters, Kafka publishers, gRPC clients, and HTTP controllers. It implements the interfaces defined in the domain and application layers.

### 7.1 Persistence

The `task-service` uses two PostgreSQL schemas side by side in the same database: the **event store** (for the write side) and the **read model** (for the query side).

**Database Schema:**

```sql
-- Event store — the source of truth for the write side
CREATE TABLE todo_events (
  id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  aggregate_id   UUID NOT NULL,
  event_type     VARCHAR(100) NOT NULL,
  payload        JSONB NOT NULL,
  version        INTEGER NOT NULL,
  occurred_on    TIMESTAMPTZ NOT NULL DEFAULT NOW(),

  -- Optimistic concurrency: no two events can have the same aggregate + version
  UNIQUE (aggregate_id, version)
);
CREATE INDEX idx_todo_events_aggregate ON todo_events (aggregate_id, version ASC);

-- Outbox — events pending Kafka publication
CREATE TABLE outbox (
  id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  event_type   VARCHAR(100) NOT NULL,
  topic        VARCHAR(200) NOT NULL,
  payload      JSONB NOT NULL,
  created_at   TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  published_at TIMESTAMPTZ NULL  -- NULL means not yet published
);
CREATE INDEX idx_outbox_unpublished ON outbox (created_at) WHERE published_at IS NULL;

-- Read model — denormalized for fast queries
CREATE TABLE todo_read_model (
  id           UUID PRIMARY KEY,
  owner_id     UUID NOT NULL,
  title        VARCHAR(255) NOT NULL,
  status       VARCHAR(50) NOT NULL,
  priority     VARCHAR(50) NOT NULL,
  due_date     DATE NULL,
  created_at   TIMESTAMPTZ NOT NULL,
  updated_at   TIMESTAMPTZ NOT NULL
);

-- Assignments within the read model
CREATE TABLE todo_assignments_read (
  todo_id     UUID NOT NULL REFERENCES todo_read_model(id) ON DELETE CASCADE,
  user_id     UUID NOT NULL,
  user_name   VARCHAR(255) NOT NULL,   -- Denormalized from user_snapshots
  user_avatar VARCHAR(500) NULL,
  role        VARCHAR(50) NOT NULL,
  assigned_at TIMESTAMPTZ NOT NULL,
  PRIMARY KEY (todo_id, user_id)
);

-- Local cache of user data from user-service events
CREATE TABLE user_snapshots (
  user_id     UUID PRIMARY KEY,
  name        VARCHAR(255) NOT NULL,
  email       VARCHAR(255) NOT NULL,
  avatar_url  VARCHAR(500) NULL,
  updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
```

```typescript
// packages/task-service/src/infrastructure/persistence/EventStore.ts
import { Pool } from 'pg';
import { DomainEvent } from '@todo-app/shared';
import { Todo } from '../../domain/model/Todo';
import { TodoId } from '../../domain/model/vo/TodoId';

export class EventStore {
  constructor(private readonly pool: Pool) {}

  // Saves all new domain events from an aggregate within a single transaction.
  // Also writes them to the outbox in the same transaction — this is the
  // key guarantee that prevents lost events.
  async save(todo: Todo, outboxTopicMap: Record<string, string>): Promise<void> {
    const client = await this.pool.connect();
    try {
      await client.query('BEGIN');

      const events = todo.pullDomainEvents();
      for (const event of events) {
        // Write to event store
        await client.query(
          `INSERT INTO todo_events (aggregate_id, event_type, payload, version, occurred_on)
           VALUES ($1, $2, $3, $4, $5)`,
          [
            event.aggregateId,
            event.eventType,
            JSON.stringify((event as any).payload),
            todo.version,
            event.occurredOn,
          ]
        );

        // Write to outbox in the same transaction
        const topic = outboxTopicMap[event.eventType] ?? 'tasks.events';
        await client.query(
          `INSERT INTO outbox (event_type, topic, payload)
           VALUES ($1, $2, $3)`,
          [event.eventType, topic, JSON.stringify({
            eventId:     event.eventId,
            eventType:   event.eventType,
            occurredOn:  event.occurredOn,
            aggregateId: event.aggregateId,
            payload:     (event as any).payload,
          })]
        );
      }

      await client.query('COMMIT');
    } catch (err) {
      await client.query('ROLLBACK');
      throw err;
    } finally {
      client.release();
    }
  }

  // Rebuilds a Todo aggregate by replaying its event history.
  async load(id: TodoId): Promise<Todo | null> {
    const result = await this.pool.query(
      `SELECT event_type, payload, occurred_on
       FROM todo_events
       WHERE aggregate_id = $1
       ORDER BY version ASC`,
      [id.value]
    );

    if (result.rows.length === 0) return null;

    // Reconstitute the aggregate from its event history
    const events = result.rows.map(row => this.deserializeEvent(row));
    return Todo.reconstitute(events);
  }

  private deserializeEvent(row: any): DomainEvent {
    // Factory that maps event_type strings back to their TypeScript classes
    const payload = row.payload;
    switch (row.event_type) {
      case 'todo.created':   return new TodoCreatedEvent(payload);
      case 'todo.assigned':  return new TodoAssignedEvent(payload);
      // ... other event types
      default:
        throw new Error(`Unknown event type: ${row.event_type}`);
    }
  }
}
```

### 7.2 Messaging (Kafka)

**Topic naming convention:** `{service-domain}.{event-noun}.{version}`

```
tasks.events.v1          ← All task domain events
users.events.v1          ← All user domain events
notifications.requests   ← Commands to the notification service
scheduler.jobs           ← Scheduled job triggers
```

```typescript
// packages/task-service/src/infrastructure/messaging/KafkaEventPublisher.ts
import { Kafka, Producer } from 'kafkajs';
import { DomainEventPublisher } from '../../application/port/DomainEventPublisher';
import { DomainEvent } from '@todo-app/shared';

export class KafkaEventPublisher implements DomainEventPublisher {
  private producer: Producer;

  constructor(kafka: Kafka) {
    this.producer = kafka.producer({
      // Idempotent producer prevents duplicate messages on retry
      idempotent: true,
      // Wait for all in-sync replicas to acknowledge — no data loss
      transactionalId: 'task-service-producer',
    });
  }

  async connect(): Promise<void> {
    await this.producer.connect();
  }

  async publish(event: DomainEvent): Promise<void> {
    await this.publishAll([event]);
  }

  async publishAll(events: DomainEvent[]): Promise<void> {
    const messages = events.map(event => ({
      // The aggregate ID as the message key ensures all events for the
      // same task go to the same Kafka partition — preserving order.
      key:   event.aggregateId,
      value: JSON.stringify({
        eventId:     event.eventId,
        eventType:   event.eventType,
        occurredOn:  event.occurredOn.toISOString(),
        aggregateId: event.aggregateId,
        payload:     (event as any).payload,
      }),
      headers: {
        'event-type':  event.eventType,
        'occurred-on': event.occurredOn.toISOString(),
        'source':      'task-service',
      },
    }));

    await this.producer.send({
      topic:    'tasks.events.v1',
      messages,
    });
  }
}
```

```typescript
// packages/task-service/src/infrastructure/messaging/consumers/UserEventConsumer.ts
// This consumer maintains the local user_snapshots table.
// It listens to user-service events and keeps our local cache fresh.

import { Consumer, Kafka } from 'kafkajs';
import { UserSnapshotRepository } from '../../persistence/UserSnapshotRepository';

export class UserEventConsumer {
  private consumer: Consumer;

  constructor(
    kafka: Kafka,
    private readonly snapshotRepo: UserSnapshotRepository,
  ) {
    this.consumer = kafka.consumer({ groupId: 'task-service-user-events' });
  }

  async start(): Promise<void> {
    await this.consumer.connect();
    await this.consumer.subscribe({ topic: 'users.events.v1', fromBeginning: false });

    await this.consumer.run({
      // Process one message at a time per partition — ensures ordering
      eachMessage: async ({ message }) => {
        const event = JSON.parse(message.value!.toString());

        switch (event.eventType) {
          case 'user.created':
          case 'user.profile_updated':
            await this.snapshotRepo.upsert({
              userId:    event.payload.userId,
              name:      event.payload.name,
              email:     event.payload.email,
              avatarUrl: event.payload.avatarUrl ?? null,
            });
            break;

          case 'user.deleted':
            await this.snapshotRepo.delete(event.payload.userId);
            // Note: The full user deletion SAGA is handled separately.
            // This consumer only handles the snapshot cleanup.
            break;
        }
      },
    });
  }
}
```

### 7.3 Outbox Pattern

The Outbox Relay is a background process that polls the `outbox` table and publishes any unpublished events to Kafka. It runs as a separate thread within the same service process.

```typescript
// packages/task-service/src/infrastructure/messaging/OutboxRelay.ts
import { Pool } from 'pg';
import { KafkaEventPublisher } from './KafkaEventPublisher';

export class OutboxRelay {
  private running = false;

  constructor(
    private readonly pool:      Pool,
    private readonly publisher: KafkaEventPublisher,
    // Poll interval in milliseconds — tune based on acceptable latency
    private readonly intervalMs: number = 1000,
  ) {}

  start(): void {
    this.running = true;
    this.poll();
  }

  stop(): void {
    this.running = false;
  }

  private async poll(): Promise<void> {
    while (this.running) {
      try {
        await this.processOutbox();
      } catch (err) {
        console.error('[OutboxRelay] Error processing outbox:', err);
      }
      await this.sleep(this.intervalMs);
    }
  }

  private async processOutbox(): Promise<void> {
    // Fetch a batch of unpublished messages — max 100 at a time
    const result = await this.pool.query(
      `SELECT id, topic, payload
       FROM outbox
       WHERE published_at IS NULL
       ORDER BY created_at ASC
       LIMIT 100`
    );

    if (result.rows.length === 0) return;

    for (const row of result.rows) {
      const event = row.payload;
      await this.publisher.publishRaw(row.topic, event);

      // Mark as published
      await this.pool.query(
        `UPDATE outbox SET published_at = NOW() WHERE id = $1`,
        [row.id]
      );
    }
  }

  private sleep(ms: number): Promise<void> {
    return new Promise(resolve => setTimeout(resolve, ms));
  }
}
```

---

## 8. Microservices

### 8.1 task-service

The `task-service` is the most complex service. It owns all task lifecycle, assignment management, subtask hierarchies, and blocking dependencies.

**Responsibilities:**
- Full CRUD and lifecycle management of `Todo` aggregates.
- Assignment management via the `task_assignments` table.
- Maintaining the `user_snapshots` local cache by consuming `users.events.v1`.
- Publishing all `tasks.events.v1` events via the Outbox relay.
- Exposing a gRPC endpoint for other services to query task metadata.

**Kafka topics consumed:** `users.events.v1`  
**Kafka topics produced:** `tasks.events.v1`  
**Database:** `taskdb` (PostgreSQL)  
**Cache:** Redis (read model projections, rate limiting)

### 8.2 user-service

**Responsibilities:**
- User registration, authentication (JWT issuance), and profile management.
- Password hashing and OAuth2 integration (Google, GitHub).
- Publishing user lifecycle events for other services to consume.
- Exposing a gRPC endpoint: `UserExists(userId)` and `GetUserProfile(userId)`.

**Kafka topics produced:** `users.events.v1`

**User domain events:**

| Event | Trigger |
|---|---|
| `user.created` | New user registered |
| `user.profile_updated` | Name or avatar changed |
| `user.email_verified` | Email confirmed |
| `user.deactivated` | Account suspended |
| `user.deleted` | Account permanently deleted — triggers SAGA |

### 8.3 notification-service

This service is a pure consumer — it has no domain logic of its own. It listens to events from other services and decides how to notify users.

**Responsibilities:**
- Sending emails via AWS SES.
- Sending push notifications via AWS SNS.
- Delivering in-app notifications via WebSocket.
- Respecting user notification preferences (do-not-disturb windows, opt-outs per notification type).

**Kafka topics consumed:**
- `tasks.events.v1` — listens for `todo.assigned`, `todo.completed`, `todo.priority_escalated`
- `users.events.v1` — listens for `user.created` (sends welcome email)
- `notifications.requests` — direct notification commands from other services

### 8.4 collaboration-service

**Responsibilities:**
- Managing Teams (create, invite members, remove members).
- Managing Workspaces (collections of tasks shared across a team).
- Fine-grained permission model: `OWNER`, `ADMIN`, `MEMBER`, `VIEWER` per workspace.
- Publishing `team.member_added` and `team.member_removed` events consumed by `task-service` for permission checks.

### 8.5 scheduler-service

**Responsibilities:**
- Running recurring jobs on a schedule (cron-style).
- Generating future instances of recurring tasks.
- Triggering the overdue escalation scan by publishing to `scheduler.jobs`.
- Calculating and scheduling reminder notifications by publishing to `notifications.requests`.

The scheduler uses an `SQS` queue with delay messages for time-based triggers, ensuring that even if the service restarts, no scheduled actions are lost.

---

## 9. Cross-Service Communication

### 9.1 Synchronous (gRPC)

gRPC is used only when a real-time response is required and eventual consistency is not acceptable. The primary case is **validating that a user exists before assigning them to a task** — you cannot defer this to an event because the API must respond to the client synchronously.

```protobuf
// proto/user.proto
syntax = "proto3";

package user;

service UserService {
  rpc UserExists (UserExistsRequest) returns (UserExistsResponse);
  rpc GetUserProfile (GetUserProfileRequest) returns (UserProfile);
}

message UserExistsRequest {
  string user_id = 1;
}

message UserExistsResponse {
  bool   exists = 1;
  string name   = 2;
}

message GetUserProfileRequest {
  string user_id = 1;
}

message UserProfile {
  string user_id    = 1;
  string name       = 2;
  string email      = 3;
  string avatar_url = 4;
}
```

The gRPC call in `AssignUserHandler` looks like this:

```typescript
// packages/task-service/src/application/command/AssignUser/AssignUserHandler.ts

async handle(command: AssignUserCommand): Promise<void> {
  const todo = await this.todoRepository.findById(TodoId.of(command.todoId));
  if (!todo) throw new ApplicationException('Todo not found.', 404);

  // Synchronous validation — must confirm user exists before writing
  const userExists = await this.userServicePort.userExists(command.userId);
  if (!userExists) {
    throw new ApplicationException(`User ${command.userId} does not exist.`, 404);
  }

  // Resolve assignment role using the policy
  const role = this.rolePolicy.apply(command.teamRole, command.userId === todo.ownerId.value);

  // Delegate to aggregate — it enforces its own invariants
  todo.assignUser(command.userId, role);

  await this.todoRepository.save(todo);
  await this.eventPublisher.publishAll(todo.pullDomainEvents());
}
```

### 9.2 Asynchronous (Kafka Events)

Asynchronous communication via Kafka is the default for everything that does not require a real-time response. The key rule is: **never make a synchronous call to another service from within a Kafka consumer handler**. Consumer handlers should be fast and never block.

**Kafka message envelope format** (all events use this shape):

```json
{
  "eventId":     "550e8400-e29b-41d4-a716-446655440000",
  "eventType":   "todo.assigned",
  "occurredOn":  "2026-03-15T14:30:00.000Z",
  "aggregateId": "7c9e6679-7425-40de-944b-e07fc1f90ae7",
  "source":      "task-service",
  "payload": {
    "todoId":     "7c9e6679-7425-40de-944b-e07fc1f90ae7",
    "userId":     "a3bb189e-8bf9-3888-9912-ace4e6543002",
    "role":       "ASSIGNEE",
    "assignedAt": "2026-03-15T14:30:00.000Z"
  }
}
```

### 9.3 User Snapshot Cache

Rather than calling `user-service` on every read request to get user names and avatars, `task-service` maintains a local `user_snapshots` table. This table is kept consistent through Kafka events.

The consistency guarantee is: the snapshot may lag behind the live user profile by up to the Kafka consumer processing latency (typically under 100ms). This is acceptable for display purposes.

```typescript
// packages/task-service/src/infrastructure/persistence/UserSnapshotRepository.ts
import { Pool } from 'pg';

export interface UserSnapshot {
  userId:    string;
  name:      string;
  email:     string;
  avatarUrl: string | null;
}

export class UserSnapshotRepository {
  constructor(private readonly pool: Pool) {}

  async upsert(snapshot: UserSnapshot): Promise<void> {
    await this.pool.query(
      `INSERT INTO user_snapshots (user_id, name, email, avatar_url, updated_at)
       VALUES ($1, $2, $3, $4, NOW())
       ON CONFLICT (user_id)
       DO UPDATE SET
         name       = EXCLUDED.name,
         email      = EXCLUDED.email,
         avatar_url = EXCLUDED.avatar_url,
         updated_at = NOW()`,
      [snapshot.userId, snapshot.name, snapshot.email, snapshot.avatarUrl]
    );
  }

  async findByIds(userIds: string[]): Promise<Map<string, UserSnapshot>> {
    const result = await this.pool.query(
      `SELECT user_id, name, email, avatar_url FROM user_snapshots WHERE user_id = ANY($1)`,
      [userIds]
    );
    const map = new Map<string, UserSnapshot>();
    for (const row of result.rows) {
      map.set(row.user_id, {
        userId:    row.user_id,
        name:      row.name,
        email:     row.email,
        avatarUrl: row.avatar_url,
      });
    }
    return map;
  }

  async delete(userId: string): Promise<void> {
    await this.pool.query(
      `DELETE FROM user_snapshots WHERE user_id = $1`,
      [userId]
    );
  }
}
```

---

## 10. SAGA Patterns

A SAGA manages a business transaction that spans multiple services. Since we cannot use a distributed database transaction, the SAGA coordinates a sequence of local transactions with compensating actions that undo previous steps if a later step fails.

### 10.1 Choreography SAGA

In a choreography SAGA, there is no central coordinator. Each service listens to events and decides what to do next, publishing its own event when done. This is simpler but harder to debug because the flow is implicit.

**Example: Task assignment notification flow**

```
[task-service]       publishes  todo.assigned
[notification-svc]   consumes   todo.assigned → sends email → publishes notification.sent
[analytics-svc]      consumes   todo.assigned → records metric
```

Each service acts independently. There is no "SAGA state" — the event log is the implicit state.

### 10.2 Orchestration SAGA

In an orchestration SAGA, a central `SAGAOrchestrator` manages the state and explicitly tells each service what to do via command events. This is more complex but gives you a clear view of the overall transaction state.

```typescript
// packages/task-service/src/infrastructure/saga/UserDeletionSagaOrchestrator.ts

export enum UserDeletionSagaState {
  STARTED              = 'STARTED',
  TASKS_REASSIGNED     = 'TASKS_REASSIGNED',
  ATTACHMENTS_DELETED  = 'ATTACHMENTS_DELETED',
  NOTIFICATIONS_SENT   = 'NOTIFICATIONS_SENT',
  COMPLETED            = 'COMPLETED',
  COMPENSATING         = 'COMPENSATING',  // Rolling back
  FAILED               = 'FAILED',
}

export interface UserDeletionSagaData {
  sagaId:        string;
  userId:        string;
  state:         UserDeletionSagaState;
  tasksToReassign: string[];   // TodoIds
  failedStep:    string | null;
  startedAt:     Date;
  updatedAt:     Date;
}
```

### 10.3 User Deletion SAGA

This is the most complex SAGA in the system. When a user is deleted from `user-service`, `task-service` must handle all tasks they owned or were assigned to.

**Happy path:**

```
user-service          publishes   user.deleted
task-service          consumes    user.deleted
  → find all tasks owned by user
  → for tasks with other assignees: transfer ownership to first assignee
  → for tasks with no other assignees: cancel the task
  → publishes tasks.reassignment_complete (or tasks.reassignment_failed)
notification-service  consumes    tasks.reassignment_complete
  → notifies new task owners
```

**Compensating transaction (if reassignment fails):**

```
If reassignment partially fails:
  → For each successfully transferred task: revert ownership
  → Publish saga.user_deletion.failed
  → user-service marks user deletion as pending manual review
```

```typescript
// packages/task-service/src/application/saga/UserDeletionSagaHandler.ts

export class UserDeletionSagaHandler {
  constructor(
    private readonly todoRepo:       TodoRepository,
    private readonly domainService:  TodoDomainService,
    private readonly sagaRepo:       SagaRepository,
    private readonly eventPublisher: DomainEventPublisher,
  ) {}

  async handle(event: UserDeletedEvent): Promise<void> {
    const { userId } = event.payload;

    // Create saga record — this is our distributed transaction log
    const sagaData: UserDeletionSagaData = {
      sagaId:          randomUUID(),
      userId,
      state:           UserDeletionSagaState.STARTED,
      tasksToReassign: [],
      failedStep:      null,
      startedAt:       new Date(),
      updatedAt:       new Date(),
    };
    await this.sagaRepo.save(sagaData);

    try {
      // Step 1: Find all open tasks owned by the deleted user
      const ownedTasks = await this.todoRepo.findAllByOwner(new OwnerId(userId));
      const openTasks  = ownedTasks.filter(t => !TodoStatus.isTerminal(t.status));

      sagaData.tasksToReassign = openTasks.map(t => t.id.value);
      await this.sagaRepo.save(sagaData);

      // Step 2: Handle each task
      const events: DomainEvent[] = [];
      for (const task of openTasks) {
        const otherAssignees = task.assignments.filter(a => a.userId !== userId);

        if (otherAssignees.length > 0) {
          // Transfer ownership to the first assignee
          task.transferOwnership(new OwnerId(otherAssignees[0].userId));
        } else {
          // No other assignees — cancel the task
          task.cancel('Owner account deleted');
        }

        await this.todoRepo.save(task);
        events.push(...task.pullDomainEvents());
      }

      // Step 3: Update saga state and publish events
      sagaData.state = UserDeletionSagaState.TASKS_REASSIGNED;
      await this.sagaRepo.save(sagaData);
      await this.eventPublisher.publishAll(events);

      sagaData.state = UserDeletionSagaState.COMPLETED;
      await this.sagaRepo.save(sagaData);

    } catch (err) {
      // Compensate — this is a simplified version; real compensation
      // would individually revert each completed step
      sagaData.state     = UserDeletionSagaState.FAILED;
      sagaData.failedStep = (err as Error).message;
      await this.sagaRepo.save(sagaData);

      await this.eventPublisher.publish(
        new SagaFailedEvent({ sagaId: sagaData.sagaId, reason: sagaData.failedStep })
      );
      throw err;
    }
  }
}
```

---

## 11. Kafka Streams & Event Processing

Beyond simple event routing, Kafka Streams enables real-time processing of event streams. The following use cases are implemented as stream processors.

**Overdue Task Detection Stream:**

This stream continuously processes `tasks.events.v1` and maintains a state store of tasks and their due dates. A punctuator runs every minute and emits `todo.overdue` events for any task whose due date has passed.

```typescript
// packages/task-service/src/infrastructure/streams/OverdueDetectionStream.ts
// This is a KafkaJS stream processor — for production, consider using
// Kafka Streams (Java) or Faust (Python) for richer stream semantics.

// Conceptual design:
// 1. Consume tasks.events.v1
// 2. Maintain in-memory state: Map<todoId, { dueDate, status }>
// 3. On every TodoCreated or DueDateChanged event: update state
// 4. On every TodoCompleted or TodoCancelled event: remove from state
// 5. Every 60 seconds: scan state for overdue tasks and publish todo.overdue
```

**Activity Feed Aggregation:**

The activity feed for each user is built by consuming all events where the user is involved (as owner or assignee) and projecting them into a `user_activity` read model.

```
Input:  tasks.events.v1 (todo.assigned, todo.completed, todo.status_changed)
Output: user_activity read model in Redis (sorted set, scored by timestamp)
```

---

## 12. AWS Services Integration

### 12.1 SQS — Scheduled Reminders

When a task is created or its due date changes, the scheduler calculates the reminder date using `DueDateReminderPolicy` and sends a **delayed SQS message**. When the message becomes visible, it triggers a Lambda that publishes to `notifications.requests`.

```typescript
// packages/scheduler-service/src/infrastructure/aws/SqsReminderScheduler.ts
import { SQSClient, SendMessageCommand } from '@aws-sdk/client-sqs';

export class SqsReminderScheduler {
  constructor(private readonly sqs: SQSClient) {}

  async scheduleReminder(props: {
    todoId:       string;
    userId:       string;
    remindAt:     Date;
    message:      string;
  }): Promise<void> {
    const delaySeconds = Math.max(
      0,
      Math.floor((props.remindAt.getTime() - Date.now()) / 1000)
    );

    // SQS max delay is 15 minutes (900 seconds)
    // For longer delays, use EventBridge Scheduler instead
    if (delaySeconds > 900) {
      await this.scheduleViaEventBridge(props);
      return;
    }

    await this.sqs.send(new SendMessageCommand({
      QueueUrl:     process.env.REMINDER_QUEUE_URL!,
      MessageBody:  JSON.stringify(props),
      DelaySeconds: delaySeconds,
    }));
  }
}
```

### 12.2 S3 — Task Attachments

File attachments on tasks are stored in S3. The `file-service` generates pre-signed URLs for direct browser-to-S3 uploads, then publishes an event when the upload is complete so `task-service` can attach the file reference to the task.

```typescript
// Generates a pre-signed URL valid for 15 minutes
const presignedUrl = await getSignedUrl(
  s3Client,
  new PutObjectCommand({
    Bucket: process.env.ATTACHMENTS_BUCKET!,
    Key:    `tasks/${taskId}/attachments/${fileId}`,
    ContentType: mimeType,
  }),
  { expiresIn: 900 }
);
```

### 12.3 Lambda — Event-Driven Processing

A Lambda function is triggered when new objects appear in the S3 attachments bucket. It validates the file (size, MIME type, virus scan trigger) and publishes an `attachment.validated` event to Kafka.

### 12.4 ElastiCache (Redis) — Read Model

The read-side query handlers use Redis to cache task list projections. The cache is invalidated whenever a relevant domain event is processed by the read model projector.

```typescript
// Cache key pattern: read:tasks:owner:{ownerId}:page:{page}:size:{size}
// TTL: 60 seconds — balances freshness with load reduction
```

---

## 13. API Layer

### 13.1 REST API Design

All endpoints follow REST conventions with cursor-based pagination for list endpoints.

**Base URL:** `/api/v1`

**Task endpoints:**

| Method | Path | Description |
|---|---|---|
| `POST` | `/tasks` | Create a new task |
| `GET` | `/tasks/:id` | Get task by ID |
| `PATCH` | `/tasks/:id` | Update task fields |
| `DELETE` | `/tasks/:id` | Soft-delete a task |
| `GET` | `/tasks` | List tasks (paginated) |
| `POST` | `/tasks/:id/assign` | Assign a user to a task |
| `DELETE` | `/tasks/:id/assignees/:userId` | Unassign a user |
| `POST` | `/tasks/:id/complete` | Mark a task as complete |
| `POST` | `/tasks/:id/block` | Add a blocking dependency |

**Request/Response example for `POST /tasks`:**

```json
// Request
{
  "title":    "Implement user authentication",
  "priority": "HIGH",
  "dueDate":  "2026-04-15",
  "teamId":   "550e8400-e29b-41d4-a716-446655440000"
}

// Response 201
{
  "id":        "7c9e6679-7425-40de-944b-e07fc1f90ae7",
  "title":     "Implement user authentication",
  "status":    "BACKLOG",
  "priority":  "HIGH",
  "dueDate":   "2026-04-15",
  "ownerId":   "a3bb189e-8bf9-3888-9912-ace4e6543002",
  "ownerName": "María García",
  "assignees": [],
  "createdAt": "2026-03-15T14:30:00.000Z"
}
```

### 13.2 Authentication

All endpoints require a valid JWT in the `Authorization: Bearer <token>` header. The API Gateway validates the token and injects the `userId` and `teamRole` into request headers before forwarding to the downstream service. Services trust these headers and must never re-validate the JWT themselves.

### 13.3 Error Response Format

All errors follow a consistent format:

```json
{
  "error": {
    "code":    "DOMAIN_VIOLATION",
    "message": "Task has reached the maximum of 10 assignees.",
    "traceId": "abc123def456"
  }
}
```

**Error codes:**

| HTTP Status | Code | Meaning |
|---|---|---|
| 400 | `VALIDATION_ERROR` | Request body failed validation |
| 400 | `DOMAIN_VIOLATION` | Business rule violated |
| 401 | `UNAUTHORIZED` | Missing or invalid JWT |
| 403 | `FORBIDDEN` | Valid JWT but insufficient permission |
| 404 | `NOT_FOUND` | Resource does not exist |
| 409 | `CONFLICT` | Optimistic concurrency conflict |
| 422 | `UNPROCESSABLE` | Request understood but semantically invalid |
| 500 | `INTERNAL_ERROR` | Unexpected server error |

---

## 14. Observability

### 14.1 Structured Logging

All services emit JSON-structured logs with a consistent set of fields. Never use `console.log` — always use the shared logger.

```typescript
// packages/shared/src/observability/Logger.ts
// All logs include: timestamp, level, service, traceId, spanId, and message.
// traceId is propagated from the incoming HTTP request header or
// generated at the Kafka consumer entry point.

logger.info('Todo created', {
  todoId:  todo.id.value,
  ownerId: todo.ownerId.value,
  title:   todo.title.value,
});
```

### 14.2 Distributed Tracing

OpenTelemetry is used for distributed tracing. Every HTTP request and Kafka message carries a `trace-id` and `span-id` in its headers. This allows you to trace a single user action across all services in Jaeger or AWS X-Ray.

The tracing context must be propagated into Kafka message headers when publishing:

```typescript
// When publishing a Kafka event, inject the current trace context:
headers: {
  'traceparent': context.traceparent,  // W3C Trace Context format
  'event-type':  event.eventType,
}
```

### 14.3 Metrics

Each service exposes a `/metrics` endpoint in Prometheus format. Key metrics to track:

- `todo_created_total` — counter of todos created per hour.
- `todo_assignment_duration_ms` — histogram of assignment operation latency.
- `kafka_consumer_lag` — gauge showing how far behind each consumer group is.
- `outbox_pending_messages` — gauge showing unpublished outbox messages (alert if > 100).
- `domain_exceptions_total` — counter of domain rule violations by type.

---

## 15. Error Handling Strategy

The project uses three distinct exception types that map to different HTTP responses.

`DomainException` signals a business rule violation. It is always the caller's fault and maps to `400 DOMAIN_VIOLATION`. Example: trying to assign more than 10 users.

`ApplicationException` signals a use-case-level error like "not found" or "forbidden." It carries an HTTP status code directly. Example: `new ApplicationException('Todo not found', 404)`.

`InfrastructureException` signals a technical failure (database unavailable, Kafka unreachable). It maps to `500 INTERNAL_ERROR` and always logs a full stack trace.

```typescript
// packages/shared/src/errors/DomainException.ts
export class DomainException extends Error {
  constructor(message: string) {
    super(message);
    this.name = 'DomainException';
  }
}
```

The global error handler in each service's HTTP layer catches all exceptions and maps them to the standard error response format described in §13.3.

---

## 16. Testing Strategy

### 16.1 Unit Tests (Domain Layer)

Domain layer tests have **zero mocks** — they test pure TypeScript objects. This is the most important category of tests and should have the highest coverage.

```typescript
// packages/task-service/test/unit/domain/Todo.test.ts
describe('Todo.create', () => {
  it('throws DomainException when title is empty', () => {
    expect(() => new Title('')).toThrow(DomainException);
  });

  it('records a TodoCreatedEvent on creation', () => {
    const todo = Todo.create({
      id:       TodoId.generate(),
      ownerId:  new OwnerId(randomUUID()),
      title:    new Title('Write unit tests'),
      priority: Priority.HIGH,
      dueDate:  null,
    });
    const events = todo.pullDomainEvents();
    expect(events).toHaveLength(1);
    expect(events[0].eventType).toBe('todo.created');
  });
});
```

### 16.2 Integration Tests (Application + Infrastructure)

Integration tests use a real PostgreSQL instance (via Docker) and test the full command/query flow. Kafka is replaced with an in-memory publisher for integration tests.

### 16.3 Contract Tests

Each service publishes a Pact consumer contract that verifies the shape of its Kafka events. When a producer changes an event schema, the contract test fails — preventing silent breaking changes in the event schema.

### 16.4 E2E Tests

End-to-end tests use a local `docker-compose.yml` environment with all services running, a real Kafka cluster, and real PostgreSQL databases. They test the full user journey: create account → create task → assign user → complete task → verify notification was sent.

---

## 17. Environment Configuration

```bash
# packages/task-service/.env.example

# Service identity
SERVICE_NAME=task-service
SERVICE_PORT=3001

# Database (write side)
DATABASE_URL=postgresql://user:password@localhost:5432/taskdb

# Redis (read model cache)
REDIS_URL=redis://localhost:6379

# Kafka
KAFKA_BROKERS=localhost:9092
KAFKA_CLIENT_ID=task-service
KAFKA_GROUP_ID=task-service-consumers

# gRPC
USER_SERVICE_GRPC_HOST=user-service:50051

# AWS
AWS_REGION=us-east-1
AWS_REMINDER_QUEUE_URL=https://sqs.us-east-1.amazonaws.com/123456789/reminders
AWS_ATTACHMENTS_BUCKET=todo-app-attachments

# Observability
OTEL_EXPORTER_OTLP_ENDPOINT=http://jaeger:4318
LOG_LEVEL=info

# Security
JWT_SECRET=your-secret-here
```

---

## 18. Glossary

**Aggregate** — A cluster of domain objects that should be treated as a single unit for data changes. Only the aggregate root is accessible from outside.

**Bounded Context** — A logical boundary within which a particular domain model is consistent and applies. In this project, each microservice is roughly one bounded context.

**CQRS** — Command Query Responsibility Segregation. Separating the write model (commands) from the read model (queries).

**Compensating Transaction** — An action that undoes the effects of a previously completed step in a SAGA when a later step fails.

**Domain Event** — An immutable record of something that happened in the domain, named in the past tense.

**DDD** — Domain-Driven Design. A software design approach that focuses on modeling the core domain accurately.

**Eventual Consistency** — A consistency model where, given no new updates, all replicas of data will eventually converge to the same value.

**Event Sourcing** — Storing the full history of domain events as the primary source of truth, deriving current state by replaying those events.

**Idempotency** — The property where applying the same operation multiple times produces the same result as applying it once. Essential for Kafka consumers that may process the same message more than once.

**Outbox Pattern** — Writing domain events to a database table in the same transaction as the state change, then relaying them to Kafka asynchronously to guarantee delivery.

**Policy** — A small, focused business algorithm that computes a decision value given a situation. Does not perform I/O.

**SAGA** — A pattern for managing distributed transactions across multiple services by coordinating a sequence of local transactions with compensating actions for failure scenarios.

**Specification** — A reusable, composable business predicate encapsulated as an object.

**User Snapshot** — A local cache in `task-service` of essential user data (name, avatar) sourced from `user-service` events, used to enrich read model responses without synchronous cross-service calls.

**Value Object** — An immutable domain object with no identity, defined entirely by its attributes. Two value objects with the same attributes are equal.

---

*This document is the authoritative architecture reference for TodoApp. All implementation decisions should be traceable to the principles described here. When in doubt, default to the stricter interpretation — a domain layer with zero infrastructure dependencies, explicit event contracts, and clear aggregate boundaries.*