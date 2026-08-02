package com.task_master.repository;

import com.task_master.entity.Attachment;
import com.task_master.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AttachmentRepository extends JpaRepository<Attachment, Long> {
    List<Attachment> findByTaskOrderByCreatedAtAsc(Task task);
}
