/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.dto.request.chat;

/**
 *
 * @author youssefmohamed
 */
public class CreatePrivateChatRequest {
 
    private Integer user1Id;
    private Integer user2Id;
    private Integer createdBy;

    public Integer getUser1Id() {
        return user1Id;
    }

    public Integer getUser2Id() {
        return user2Id;
    }

    public Integer getCreatedBy() {
        return createdBy;
    }
}