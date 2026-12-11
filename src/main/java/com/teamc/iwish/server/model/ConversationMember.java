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
public class ConversationMember {

    private Integer conversationId;
    private Integer userId;
    private OffsetDateTime joinedAt;
    private OffsetDateTime leftAt;

    public ConversationMember(
            Integer conversationId,
            Integer userId,
            OffsetDateTime joinedAt,
            OffsetDateTime leftAt
    ) {
        this.conversationId = conversationId;
        this.userId = userId;
        this.joinedAt = joinedAt;
        this.leftAt = leftAt;
    }

    public Integer getConversationId() {
        return conversationId;
    }

    public Integer getUserId() {
        return userId;
    }

    public OffsetDateTime getJoinedAt() {
        return joinedAt;
    }

    public OffsetDateTime getLeftAt() {
        return leftAt;
    }
}