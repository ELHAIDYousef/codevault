package com.enset.codevault.snippet.mapper;

import com.enset.codevault.snippet.dto.SnippetResponse;
import com.enset.codevault.snippet.dto.UserSummaryResponse;
import com.enset.codevault.snippet.entity.Snippet;
import com.enset.codevault.tag.entity.Tag;
import com.enset.codevault.user.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * @author ELHAID Yousef
 **/
@Mapper(componentModel = "spring")
public interface SnippetMapper {

    @Mapping(target = "owner", source = "owner")
    @Mapping(target = "tags", source = "tags")
    SnippetResponse toResponse(Snippet snippet);

    UserSummaryResponse toUserSummary(User user);

    default String tagToName(Tag tag) {
        return tag.getName();
    }


}