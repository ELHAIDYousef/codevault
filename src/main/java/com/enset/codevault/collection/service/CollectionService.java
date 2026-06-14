package com.enset.codevault.collection.service;

import com.enset.codevault.collection.dto.CollectionResponse;
import com.enset.codevault.collection.dto.CollectionShareResponse;
import com.enset.codevault.collection.dto.CreateCollectionRequest;
import com.enset.codevault.collection.dto.UpdateCollectionRequest;
import com.enset.codevault.collection.entity.Collection;
import com.enset.codevault.collection.mapper.CollectionMapper;
import com.enset.codevault.collection.repository.CollectionRepository;
import com.enset.codevault.common.enums.Visibility;
import com.enset.codevault.exception.CollectionNotFoundException;
import com.enset.codevault.exception.InvalidShareTokenException;
import com.enset.codevault.exception.SnippetNotFoundException;
import com.enset.codevault.exception.SnippetNotInCollectionException;
import com.enset.codevault.snippet.entity.Snippet;
import com.enset.codevault.snippet.repository.SnippetRepository;
import com.enset.codevault.user.entity.User;
import com.enset.codevault.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * @author ELHAID Yousef
 **/
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CollectionService {

    private final CollectionRepository collectionRepository;
    private final SnippetRepository snippetRepository;
    private final UserRepository userRepository;
    private final CollectionMapper collectionMapper;

    @Transactional
    public CollectionResponse create(CreateCollectionRequest request, String email) {
        User owner = userRepository.findByEmail(email).orElseThrow();

        Collection collection = Collection.builder()
                .name(request.getName())
                .description(request.getDescription())
                .visibility(request.getVisibility() != null
                        ? request.getVisibility() : Visibility.PRIVATE)
                .owner(owner)
                .build();

        return collectionMapper.toResponse(collectionRepository.save(collection));
    }

    public List<CollectionResponse> getMyCollections(String email) {
        return collectionRepository.findAllByOwnerEmail(email)
                .stream()
                .map(collectionMapper::toResponse)
                .toList();
    }

    public CollectionResponse getById(Long id, String email) {
        return collectionRepository.findWithDetailsByIdAndOwnerEmail(id, email)
                .map(collectionMapper::toResponse)
                .orElseThrow(() -> new CollectionNotFoundException(id));
    }

    @Transactional
    public CollectionResponse update(Long id, UpdateCollectionRequest request, String email) {
        Collection collection = collectionRepository
                .findWithDetailsByIdAndOwnerEmail(id, email)
                .orElseThrow(() -> new CollectionNotFoundException(id));

        if (request.getName() != null) collection.setName(request.getName());
        if (request.getDescription() != null) collection.setDescription(request.getDescription());
        if (request.getVisibility() != null) collection.setVisibility(request.getVisibility());

        return collectionMapper.toResponse(collection);
    }

    @Transactional
    public void delete(Long id, String email) {
        Collection collection = collectionRepository
                .findWithDetailsByIdAndOwnerEmail(id, email)
                .orElseThrow(() -> new CollectionNotFoundException(id));

        collectionRepository.delete(collection);
    }

    @Transactional
    public CollectionResponse addSnippet(Long collectionId, Long snippetId, String email) {
        Collection collection = collectionRepository
                .findWithDetailsByIdAndOwnerEmail(collectionId, email)
                .orElseThrow(() -> new CollectionNotFoundException(collectionId));

        if (collectionRepository.snippetExistsInCollection(collectionId, snippetId)) {
            return collectionMapper.toResponse(collection);
        }

        Snippet snippet = snippetRepository.findById(snippetId)
                .orElseThrow(() -> new SnippetNotFoundException(snippetId));

        collection.getSnippets().add(snippet);

        return collectionMapper.toResponse(collection);
    }

    @Transactional
    public void removeSnippet(Long collectionId, Long snippetId, String email) {
        Collection collection = collectionRepository
                .findWithDetailsByIdAndOwnerEmail(collectionId, email)
                .orElseThrow(() -> new CollectionNotFoundException(collectionId));

        if (!collectionRepository.snippetExistsInCollection(collectionId, snippetId)) {
            throw new SnippetNotInCollectionException(snippetId, collectionId);
        }

        collection.getSnippets().removeIf(s -> s.getId().equals(snippetId));
    }

    @Transactional
    public CollectionShareResponse generateShareToken(Long id, String email) {
        Collection collection = collectionRepository
                .findWithDetailsByIdAndOwnerEmail(id, email)
                .orElseThrow(() -> new CollectionNotFoundException(id));

        if (collection.getShareToken() != null) {
            return new CollectionShareResponse(
                    collection.getId(),
                    collection.getShareToken(),
                    "/public/collections/" + collection.getShareToken()
            );
        }

        if (collection.getVisibility() != Visibility.PUBLIC) {
            collection.setVisibility(Visibility.PUBLIC);
        }

        String token = UUID.randomUUID().toString().replace("-", "");
        collection.setShareToken(token);

        return new CollectionShareResponse(
                collection.getId(),
                token,
                "/public/collections/" + token
        );
    }

    @Transactional
    public void revokeShareToken(Long id, String email) {
        Collection collection = collectionRepository
                .findWithDetailsByIdAndOwnerEmail(id, email)
                .orElseThrow(() -> new CollectionNotFoundException(id));

        if (collection.getShareToken() == null) {
            throw new InvalidShareTokenException("none");
        }

        collection.setShareToken(null);
    }

    public CollectionResponse getByShareToken(String token) {
        return collectionRepository.findWithDetailsByShareToken(token)
                .filter(c -> c.getVisibility() == Visibility.PUBLIC)
                .map(collectionMapper::toResponse)
                .orElseThrow(() -> new InvalidShareTokenException(token));
    }

    public boolean isOwner(Long id, String email) {
        return collectionRepository.existsByIdAndOwnerEmail(id, email);
    }
}