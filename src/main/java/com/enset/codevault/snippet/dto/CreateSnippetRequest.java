package com.enset.codevault.snippet.dto;

import com.enset.codevault.common.enums.Visibility;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author ELHAID Yousef
 **/
@Getter
@Setter
public class CreateSnippetRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title cannot exceed 200 characters")
    private String title;

    @Size(max = 2000, message = "Description cannot exceed 2000 characters")
    private String description;

    @NotBlank(message = "Code is required")
    private String code;

    @NotBlank(message = "Language is required")
    @Size(max = 50)
    private String language;

    private Visibility visibility;

    @Size(max = 10, message = "Maximum 10 tags allowed")
    private List<@Size(max = 50, message = "Tag name cannot exceed 50 characters") String> tags;
}