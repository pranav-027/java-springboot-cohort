package com.codingshuttle.securityApplication.services.impl;

import java.util.List;
import java.util.Objects;

import com.codingshuttle.securityApplication.dtos.PostDto;
import com.codingshuttle.securityApplication.entities.PostEntity;
import com.codingshuttle.securityApplication.entities.User;
import com.codingshuttle.securityApplication.exceptions.ResourceNotFoundException;
import com.codingshuttle.securityApplication.repository.PostEntityRepository;
import com.codingshuttle.securityApplication.services.PostService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import com.codingshuttle.securityApplication.exceptions.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import javax.swing.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class PostServiceImpl implements PostService {

	private final ModelMapper modelMapper;

	private final PostEntityRepository postEntityRepository;

	@Override
	public List getAllPosts() {
		return postEntityRepository.findAll()
				.stream()
				.map(postEntity -> modelMapper.map(postEntity, PostDto.class))
				.toList();
	}

	@Override
	public PostDto createNewPost(PostDto postDto) {
		PostEntity postEntity = modelMapper.map(postDto, PostEntity.class);
		postEntity.setId(null); // Ensure the ID is null so that a new entity is created

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AuthenticationException("User is not authenticated");
        }
        User user = (User) authentication.getPrincipal();
        postEntity.setAuthor(user); // Set the authenticated user as the author of the post
		return modelMapper.map(postEntityRepository.save(postEntity), PostDto.class);
	}

	@Override
	public PostDto getPostById(Long postId) {

		UsernamePasswordAuthenticationToken authentication = (UsernamePasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();
		User user  = (User) Objects.requireNonNull(authentication).getPrincipal();

		log.info("User {}", user);
		log.info("{}", authentication.getDetails());

		PostEntity postEntity = postEntityRepository.findById(postId).orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + postId));
		return modelMapper.map(postEntity, PostDto.class);
	}

	@Override
	public PostDto updatePost(Long postId, PostDto postDto) {
		PostEntity postEntity = postEntityRepository.findById(postId).orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + postId));
		PostEntity updatablePostEntity = modelMapper.map(postDto, PostEntity.class);
		updatablePostEntity.setId(postEntity.getId());
		return modelMapper.map(postEntityRepository.save(updatablePostEntity), PostDto.class);
	}
}
