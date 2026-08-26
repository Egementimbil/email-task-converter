package com.egemen.emailtaskconverter.repository;

import com.egemen.emailtaskconverter.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, String> {
}
