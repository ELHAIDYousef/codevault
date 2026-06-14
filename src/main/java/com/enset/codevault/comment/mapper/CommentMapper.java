package com.enset.codevault.comment.mapper;

import com.enset.codevault.comment.dto.AuthorResponse;
import com.enset.codevault.comment.dto.CommentResponse;
import com.enset.codevault.comment.entity.Comment;
import com.enset.codevault.user.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * @author ELHAID Yousef
 **/
@Mapper(componentModel = "spring")
public interface CommentMapper {

    @Mapping(target = "author", source = "author")
    @Mapping(target = "snippetId", source = "snippet.id")
    @Mapping(target = "parentId", source = "parent.id")
    @Mapping(target = "replies", source = "replies")
    @Mapping(target = "taggedUser", source = "taggedUser")
    CommentResponse toResponse(Comment comment);



    AuthorResponse toAuthorResponse(User user);
}