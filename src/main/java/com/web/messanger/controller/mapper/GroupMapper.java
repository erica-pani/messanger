package com.web.messanger.controller.mapper;

import com.web.messanger.model.ChatMessage;
import com.web.messanger.model.Group;
import com.web.messanger.model.dtos.GroupResponseDTO;
import com.web.messanger.model.dtos.MessageResponseDTO;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface GroupMapper {

  @Mapping(target = "lastSendMessage", source = ".", qualifiedByName = "verarbeiteGesamtenRecord")
  GroupResponseDTO toGroupDTO(Group group);

  @Mapping(target = "messageId", source = "id")
  @Mapping(target = "senderName", source = ".", qualifiedByName = "isPresent")
  @Mapping(target = "groupId", source = "group.id")
  MessageResponseDTO toMessageResponseDTO(ChatMessage message);

  @Named("verarbeiteGesamtenRecord")
  default MessageResponseDTO verarbeiteGesamtenRecord(Group group) {
    if (group.getMessages() == null || group.getMessages().isEmpty()) {
      return null;
    }
    List<ChatMessage> list = new ArrayList<>(group.getMessages());
    list.sort(Comparator.comparingLong(ChatMessage::getId).reversed());
    return toMessageResponseDTO(list.get(0));
  }

  @Named("isPresent")
  default String isPresent(ChatMessage message) {
    return message.getSender() != null ? message.getSender().getUsername() : "unbekannt";
  }
}
