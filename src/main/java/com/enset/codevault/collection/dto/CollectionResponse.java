package com.enset.codevault.collection.dto;

import com.enset.codevault.common.enums.Visibility;
import com.enset.codevault.snippet.dto.SnippetResponse;
import com.enset.codevault.snippet.dto.UserSummaryResponse;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author ELHAID Yousef
 **/
@Getter
@Builder
public class CollectionResponse {

    private Long id;
    private String name;
    private String description;
    private Visibility visibility;
    private String shareToken;
    private UserSummaryResponse owner;
    private List<SnippetResponse> snippets;
    private int snippetCount;
    private LocalDateTime createdAt;
}