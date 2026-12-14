/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.dto.request.chat;

/**
 *
 * @author youssefmohamed
 */
public class GetMessagesRequest {
    
    private Integer conversationId;
    private Integer userId;
    private Integer limit;
    private Integer offset;

    public Integer getConversationId() {
        return conversationId;
    }

    public Integer getUserId() {
        return userId;
    }

    public Integer getLimit() {
        return limit;
    }

    public Integer getOffset() {
        return offset;
    }
}