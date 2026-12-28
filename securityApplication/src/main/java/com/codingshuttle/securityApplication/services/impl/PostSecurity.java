package com.codingshuttle.securityApplication.services.impl;

import com.codingshuttle.securityApplication.dtos.PostDto;
import com.codingshuttle.securityApplication.entities.User;
import com.codingshuttle.securityApplication.services.PostService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class PostSecurity {

    private final PostService postService;

    public PostSecurity(PostService postService) {
        this.postService = postService;
    }

    public boolean isOwnerOfPost(Long postId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || !(authentication.getPrincipal() instanceof User user)) {
            return false;
        }
        PostDto post = postService.getPostById(postId);
        return post.getAuthor().getId().equals(user.getId());
    }

}
