package com.web.messanger.model.dtos;

public record GroupResponseDTO(
    Long id, String name, boolean isPrivate, MessageResponseDTO lastSendMessage) {}
