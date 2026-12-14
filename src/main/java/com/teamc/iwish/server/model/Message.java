/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.model;

import java.time.OffsetDateTime;

/**
 *
 * @author youssefmohamed
 */
public class Message {

    private Integer id;
    private Integer conversationId;
    private Integer senderId;
    private String content;
    private OffsetDateTime createdAt;

    public Message(
            Integer id,
            Integer conversationId,
            Integer senderId,
            String content,
            OffsetDateTime createdAt
    ) {
        this.id = id;
        this.conversationId = conversationId;
        this.senderId = senderId;
        this.content = content;
        this.createdAt = createdAt;
    }

    public Integer getId() {
        return id;
    }

    public Integer getConversationId() {
        return conversationId;
    }

    public Integer getSenderId() {
        return senderId;
    }

    public String getContent() {
        return content;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}