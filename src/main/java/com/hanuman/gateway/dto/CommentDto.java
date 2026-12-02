package com.hanuman.gateway.dto;

public record CommentDto(Long postId, Long id, String name, String email, String body) {}
