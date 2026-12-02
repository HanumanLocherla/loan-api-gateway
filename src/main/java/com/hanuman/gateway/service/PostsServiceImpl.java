package com.hanuman.gateway.service;

import com.hanuman.gateway.dto.CommentDto;
import com.hanuman.gateway.dto.PageResponse;
import com.hanuman.gateway.dto.PostDto;
import com.hanuman.gateway.service.client.PostsApiClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class PostsServiceImpl {

    private final PostsApiClient postsApiClient;

    PostsServiceImpl(PostsApiClient postsApiClient) {
        this.postsApiClient = postsApiClient;
    }

    public Flux<PostDto> getAllPosts() {
        return postsApiClient.getAllPosts();
    }

    public Flux<PostDto> getPostsByUserId(Long userId) {
        return postsApiClient.getPostsByUserId(userId);
    }

    public Mono<PostDto> getPostById(String postId) {
        return postsApiClient.getPostById(postId);
    }

    public Mono<PageResponse<CommentDto>> getPaginatedComments(int page, int size) {
        return null;
    }
}
