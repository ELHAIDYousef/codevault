package com.enset.codevault.collection.mapper;

import com.enset.codevault.collection.dto.CollectionResponse;
import com.enset.codevault.collection.entity.Collection;
import com.enset.codevault.snippet.mapper.SnippetMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * @author ELHAID Yousef
 **/
@Mapper(componentModel = "spring", uses = {SnippetMapper.class})
public interface CollectionMapper {

    @Mapping(target = "owner", source = "owner")
    @Mapping(target = "snippets", source = "snippets")
    @Mapping(target = "snippetCount", expression = "java(collection.getSnippets().size())")
    CollectionResponse toResponse(Collection collection);
}