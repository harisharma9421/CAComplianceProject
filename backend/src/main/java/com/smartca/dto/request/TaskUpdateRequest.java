package com.smartca.dto.request;

import com.smartca.enums.Priority;
import com.smartca.enums.TaskStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskUpdateRequest {

    @Size(max = 250)
    private String title;

    @Size(max = 2000)
    private String description;

    private TaskStatus status;
    private Priority priority;
    private LocalDate dueDate;

    @Min(0)
    @Max(100)
    private Integer progressPercent;

    @Size(max = 1000)
    private String completionNotes;
}
