/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.dto.request.chat;

/**
 *
 * @author youssefmohamed
 */
public class SendMessageRequest {

    private Integer conversationId;
    private Integer userId;
    private String content;

    public Integer getConversationId() {
        return conversationId;
    }

    public Integer getUserId() {
        return userId;
    }

    public String getContent() {
        return content;
    }
}