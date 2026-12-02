package com.hanuman.gateway.controller;

import com.hanuman.gateway.dto.CommentDto;
import com.hanuman.gateway.dto.PageResponse;
import com.hanuman.gateway.dto.PostDto;
import com.hanuman.gateway.service.PostsServiceImpl;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import javax.print.attribute.standard.Media;
import java.util.Map;

@RestController
@RequestMapping("/gateway/api/v1/posts")
public class PostDataController {

    private final PostsServiceImpl postService;

    PostDataController(PostsServiceImpl postService) {
        this.postService = postService;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Flux<PostDto> getAllPosts(@RequestParam(required = false) Long userId) {
        return userId != null
                ? postService.getPostsByUserId(userId)
                : postService.getAllPosts();
    }

    @GetMapping(value = "/{postId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<PostDto> getPostsById(@PathVariable String postId) {
        return postService.getPostById(postId);
    }

    @PostMapping
    public Mono<String> addPost(@RequestBody Map<String, Object> body) {
        return Mono.just("Post added successfully");
    }

    @PutMapping(value = "/{postId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<String> updatePost(@RequestBody PostDto postDto) {
        return Mono.just("Post updated successfully");
    }


    @GetMapping("/comments")
    public Flux<PageResponse> getComments(@RequestParam int page, @RequestParam int size) {
        return null;
    }
}
