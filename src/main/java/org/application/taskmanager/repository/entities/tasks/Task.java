package org.application.taskmanager.repository.entities.tasks;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Setter
@Getter
@Entity
@Table(name = "tasks")
@NamedEntityGraph(name = "task.content",
attributeNodes = {
        @NamedAttributeNode("contentOfTaskId")
})
public class Task {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String title;
    @Column(nullable = false)
    private LocalDateTime deadline;
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    private ContentOfTask contentOfTaskId;
    @Column
    private Boolean importantInfo;
    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL)
    private List<FragmentedTask> fragmentedTasks = new ArrayList<>();

    public Task() {}

    public Task(String title, LocalDateTime deadline, ContentOfTask contentOfTaskId, Boolean importantInfo) {
        this.title = title;
        this.deadline = deadline;
        this.contentOfTaskId = contentOfTaskId;
        this.importantInfo = importantInfo;
    }

    @Override
    public String toString() {
        return "Task{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", deadline=" + deadline +
                ", contentOfTaskId=" + contentOfTaskId.getId() +
                ", importantInfo=" + importantInfo +
                '}';
    }

    public String toLinkedString(){
        return "Task{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", deadline=" + deadline +
                ", contentOfTaskId=" + contentOfTaskId.toString() +
                ", importantInfo=" + importantInfo +
                '}';
    }


    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Task task)) return false;
        return Objects.equals(id, task.id) && Objects.equals(title, task.title) && Objects.equals(deadline, task.deadline) && Objects.equals(contentOfTaskId, task.contentOfTaskId) && Objects.equals(importantInfo, task.importantInfo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, deadline, contentOfTaskId, importantInfo);
    }
}


